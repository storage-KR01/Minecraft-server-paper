"""Take an online gameplay snapshot. Only publish our own fast-forward commits."""
import fcntl, os, re, shutil, sqlite3, subprocess, tempfile, time
from datetime import datetime, timezone
from pathlib import Path

REF='refs/heads/version26-3'
URL='https://github.com/storage-KR01/Minecraft-server-paper.git'
DB='plugins/BackPacksPlus/backpacks.db'
DATA={DB,'whitelist.json','usercache.json','ops.json','banned-players.json',
      'plugins/BetterRIP/graves.yml','plugins/TeaWaystones/locations.yml',
      'plugins/DynLight/players.yml','server.properties','world/level.dat','world/level.dat_old'}
WORLD=re.compile(r'world/(?:players/(?:data|stats|advancements)/[0-9a-f-]{36}\.(?:dat|dat_old|json)|'
                 r'(?:dimensions/minecraft/(?:the_nether|overworld|the_end)/)?data/(?:paper|minecraft)/[\w/.-]+\.dat|'
                 r'dimensions/minecraft/(?:the_nether|overworld|the_end)/(?:entities|poi|region)/r\.-?\d+\.-?\d+\.mca)')
PREFIX='backup: Paper gameplay '
MIB=1024**2

def git(*args,index=None,data=None):
    env=os.environ.copy()
    if index: env['GIT_INDEX_FILE']=str(index.absolute())
    return subprocess.check_output(['git','-c','gc.auto=0','-c','pack.threads=1','-c','pack.windowMemory=64m',*args],
                                   env=env,input=data,text=True).rstrip('\n')

def require(ok,msg):
    if not ok: raise RuntimeError(msg)

def remote():
    return git('ls-remote','--exit-code','origin',REF).split()[0]

def push(sha):
    git('push','origin',sha+':'+REF)
    require(remote()==sha,'Remote SHA mismatch')
    print('Verified on GitHub',sha)

def flush():
    log=Path('logs/latest.log')
    with log.open(errors='replace') as f:
        f.seek(0,2)
        subprocess.run(['ops/console','save-all flush'],check=True)
        for _ in range(360):
            if 'Saved the game' in f.read(): return
            time.sleep(.5)
    raise RuntimeError('Paper save not confirmed')

def files():
    names=set(DATA)
    names.update(str(p) for p in Path('world').rglob('*') if WORLD.fullmatch(str(p)))
    names.update(str(p) for p in Path('plugins/Chunky/tasks/minecraft').glob('*.properties')
                 if p.stem in ('overworld','the_nether','the_end'))
    result={}
    for name in names:
        p=Path(name)
        require(p.resolve()==p.absolute() and p.is_file(),'Missing or unsafe file '+name)
        s=p.stat()
        require(s.st_size<=100*MIB,'Review for path-specific Git LFS: '+name)
        result[name]=(s.st_size,s.st_mtime_ns,s.st_ino)
    return result

def snapshot(idx,tmp):
    tracked=set(git('ls-files').splitlines())
    for attempt in range(4):
        before=files()
        deleted={p for p in tracked if WORLD.fullmatch(p) and p not in before}
        require(len(deleted)<100 and not any(p.endswith('.mca') for p in deleted),'Review missing world files')
        # Reuse index stat cache, then retry if Paper wrote while Git was reading.
        paths=sorted((before.keys()|deleted)-{DB})
        git('add','-A','--pathspec-from-file=-',index=idx,data='\n'.join(paths)+'\n')
        with sqlite3.connect('file:'+DB+'?mode=ro',uri=True) as src, sqlite3.connect(tmp/'bag') as dest:
            if src.execute('pragma journal_mode').fetchone()[0]=='wal':
                src.backup(dest)
            else:
                # A read transaction excludes rollback-mode writers during this small copy.
                src.execute('BEGIN')
                src.execute('SELECT count(*) FROM sqlite_master').fetchone()
                shutil.copyfile(DB,tmp/'bag')
        with sqlite3.connect(tmp/'bag') as check:
            require(check.execute('pragma quick_check').fetchone()==('ok',),'Bad backpack database')
        blob=git('hash-object','-w',str(tmp/'bag'))
        git('update-index','--add','--cacheinfo','100644',blob,DB,index=idx)
        if before==files(): break
    else: raise RuntimeError('World still changing, retry next interval')
    props=git('show',':server.properties',index=idx)+'\n'
    require(subprocess.check_output(['ops/clean-public','server.properties'],text=True,input=props)==props,
            'Unsafe server.properties')
    return before

def publish(idx,tmp,base,sizes):
    changes=git('diff','--cached','--name-only',base,index=idx).splitlines()
    require(all(p in sizes or WORLD.fullmatch(p) for p in changes),'Unexpected staged path')
    if not changes:
        print('No gameplay changes')
        return
    groups=[[]]
    size=0
    for name in changes:
        n=sizes.get(name,(0,))[0]
        if size+n>850*MIB:
            groups.append([])
            size=0
        groups[-1].append(name)
        size+=n
    staged=tmp/'partial'
    git('read-tree',base,index=staged)
    stamp=datetime.now(timezone.utc).strftime('%Y-%m-%d %H:%M UTC')
    for i,names in enumerate(groups,1):
        if i<len(groups):
            git('update-index','--force-remove','--stdin',data='\n'.join(names)+'\n',index=staged)
            entries=git('ls-files','-s','--',*names,index=idx)
            if entries: git('update-index','--index-info',data=entries+'\n',index=staged)
            current=staged
        else: current=idx
        tree=git('write-tree',index=current)
        msg=f'{PREFIX}{stamp} ({i}/{len(groups)})'
        sha=git('commit-tree',tree,'-p',base,'-m',msg)
        # Only hold the real index lock during the short compare-and-swap.
        lock=Path('.git/index.lock')
        with lock.open('xb') as out:
            try:
                require(git('symbolic-ref','HEAD')==REF and not git('diff','--cached','--name-only',base),
                        'Branch or index changed')
                out.write(current.read_bytes())
                out.flush()
                git('update-ref','-m',msg,REF,sha,base)
                lock.replace('.git/index')
            finally:
                if not out.closed and lock.exists() and os.fstat(out.fileno()).st_ino==lock.stat().st_ino:
                    lock.unlink()
        print(msg,len(names),'files')
        push(sha)
        base=sha

def main():
    lock=open('.git/chunky-batches.lock','a')
    try: fcntl.flock(lock,fcntl.LOCK_EX|fcntl.LOCK_NB)
    except BlockingIOError:
        print('Chunky or backup busy, skipping this interval')
        return
    require(git('symbolic-ref','HEAD')==REF and git('remote','get-url','--push','--all','origin')==URL
            and git('remote','get-url','origin')==URL,'Unexpected branch or remote')
    require(not git('diff','--cached','--name-only'),'Manual changes staged')
    base=git('rev-parse','HEAD')
    upstream=remote()
    if upstream!=base:
        git('merge-base','--is-ancestor',upstream,base)
        require(all(m.startswith(PREFIX) for m in git('log','--format=%s',upstream+'..'+base).splitlines()),
                'Unpublished manual commit')
        push(base)
    if subprocess.call(['systemctl','is-active','--quiet','mc-paper']):
        print('Paper inactive, skipping this interval')
        return
    require(shutil.disk_usage('.').free>6*1024**3,'Less than 6 GiB free')
    flush()
    with tempfile.TemporaryDirectory(dir='.git') as d:
        tmp=Path(d)
        idx=tmp/'snapshot'
        shutil.copyfile('.git/index',idx)
        require(not git('diff','--cached','--name-only',base,index=idx),'Index changed before snapshot')
        sizes=snapshot(idx,tmp)
        publish(idx,tmp,base,sizes)

if __name__=='__main__': main()
