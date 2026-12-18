#!/usr/bin/env python3
"""Run increasing Chunky square radii for the selected dimension, publish just terrain and POI."""
import argparse, os, shutil, subprocess, time, zlib, re, fcntl
from pathlib import Path

ROOT=Path(__file__).resolve().parents[1]
os.chdir(ROOT)
LOG=Path('logs/latest.log')
dimension='overworld'
BASE=Path('world/dimensions/minecraft')/dimension
limit=5500
BRANCH='version26-3'
os.environ['GIT_TERMINAL_PROMPT']='0'

def run(*args,timeout=900):
    return subprocess.check_output(args,text=True,timeout=timeout).strip()

def git(*args):
    return run('git','-c','pack.threads=1','-c','pack.windowMemory=96m','-c','gc.auto=0',*args)

def command(s):
    run('ops/console',s,timeout=10)

def mark():
    return LOG.stat().st_size

def wait(start,pattern,seconds):
    limit=time.monotonic()+seconds
    with LOG.open(errors='replace') as f:
        f.seek(start)
        while time.monotonic()<limit:
            line=f.readline()
            if not line:
                time.sleep(.4)
                continue
            if re.search(pattern,line):
                print(line.strip(),flush=True)
                return
    raise RuntimeError('Timeout: '+pattern)

def checkrepo():
    if git('branch','--show-current')!=BRANCH or git('diff','--cached','--name-only'):
        raise RuntimeError('Wrong branch or unrelated staged changes')
    if git('rev-parse','HEAD')!=git('rev-parse','origin/'+BRANCH):
        raise RuntimeError('Upstream changed, review before continuing')

def resources():
    mem=int(re.search(r'MemAvailable:\s+(\d+)',Path('/proc/meminfo').read_text())[1])//1024
    return (mem,shutil.disk_usage('.').free//1048576)

def watch(r,adopt):
    start=mark()
    if not adopt:
        for cmd in [f'world minecraft:{dimension}','shape square','center 0 0',f'radius {r}','start']:
            command('chunky '+cmd)
        wait(start,rf'Task started in minecraft:{dimension} for the square region centered at 0, 0 with radius {r}\.',45)
    else:
        s=LOG.read_text(errors='replace')
        key=f'Task started in minecraft:{dimension} for the square region centered at 0, 0 with radius {r}.'
        if key not in s or 'Task started in ' in s.rsplit(key,1)[1]:
            raise RuntimeError('No matching task to adopt')
        start=len(s[:s.rindex(key)].encode())
    last=time.monotonic()
    report=0
    identity=LOG.stat().st_ino
    with LOG.open(errors='replace') as f:
        f.seek(start)
        while True:
            line=f.readline()
            if not line:
                time.sleep(2)
                mem,free=resources()
                if free<5120 or mem<420:
                    command('chunky pause')
                    raise RuntimeError(f'Paused for resources: {mem} MiB available, {free} MiB disk')
                if LOG.stat().st_ino!=identity or time.monotonic()-last>600:
                    raise RuntimeError('Server restarted or no progress for 10 minutes')
                continue
            if '[Chunky]' not in line: continue
            if f'Task finished for minecraft:{dimension}.' in line:
                print(line.strip(),flush=True)
                return
            if 'Task paused for' in line or 'Task stopped for' in line:
                raise RuntimeError(line)
            if f'Task running for minecraft:{dimension}.' in line:
                last=time.monotonic()
                if last-report>=60:
                    print(line.strip(),resources(),flush=True)
                    report=last

def check_chunks(r):
    # Verify generated chunks inside the requested block square including both edges.
    lo=(-r)//16
    hi=r//16
    missing=[]
    for rx in range(lo//32,hi//32+1):
        for rz in range(lo//32,hi//32+1):
            path=BASE/'region'/f'r.{rx}.{rz}.mca'
            with path.open('rb') as f:
                hdr=f.read(4096)
                for x in range(max(lo,rx*32),min(hi+1,rx*32+32)):
                    for z in range(max(lo,rz*32),min(hi+1,rz*32+32)):
                        i=((x%32)+(z%32)*32)*4
                        off=int.from_bytes(hdr[i:i+3],'big')
                        if off:
                            f.seek(off*4096)
                            size=int.from_bytes(f.read(4),'big')
                            codec=f.read(1)
                            if codec!=b'\x02' or size<2 or size>hdr[i+3]*4096-4:
                                raise RuntimeError(f'Unexpected region format at {x},{z}')
                            data=zlib.decompress(f.read(size-1))
                            if b'\x08\x00\x06Status\x00\x0eminecraft:full' in data: continue
                        missing.append((x,z))
    print('Radius',r,'checked',(hi-lo+1)**2,'chunks, missing:',len(missing),missing[:5],flush=True)
    return not missing

def publish(r):
    for attempt in range(3):
        start=mark()
        command('save-all flush')
        wait(start,'Saved the game',180)
        if check_chunks(r):break
        time.sleep(8)
    else: raise RuntimeError('Coverage incomplete')
    checkrepo()
    paths=[str(BASE/p) for p in ['region','poi'] if (BASE/p).is_dir()]
    for folder in paths:
        for p in Path(folder).glob('*.mca'):
            if p.stat().st_size>100*1024**2:
                raise RuntimeError('Review file for path-specific LFS: '+str(p))
    git('add','--',*[p+'/r.*.*.mca' for p in paths if any(Path(p).glob('r.*.*.mca'))])
    staged=git('diff','--cached','--name-only').splitlines()
    if any(not re.fullmatch(str(BASE)+r'/(region|poi)/r\.-?\d+\.-?\d+\.mca',p) for p in staged):
        raise RuntimeError('Unexpected file staged')
    if staged:
        print(git('commit','-m',f'world: Chunky {dimension} square radius {r} at 0,0 ({r//500}/{limit//500})','--quiet'),flush=True)
    sha=git('rev-parse','HEAD')
    for delay in (0,15,45,120):
        time.sleep(delay)
        try:
            git('push','origin',BRANCH)
            if git('ls-remote','origin','refs/heads/'+BRANCH).split()[0]==sha:
                print('PUSHED',r,sha,'files',len(staged),flush=True)
                return
        except (subprocess.CalledProcessError,subprocess.TimeoutExpired) as err:
            print(err,flush=True)
    raise RuntimeError('Push failed; no further generation')

if __name__=='__main__':
    parser=argparse.ArgumentParser()
    parser.add_argument('first',type=int,choices=range(500,5501,500))
    parser.add_argument('--adopt',action='store_true')
    parser.add_argument('--dimension', choices=['overworld','the_nether'],default='overworld')
    opts=parser.parse_args()
    dimension=opts.dimension
    BASE=BASE.parent/dimension
    limit=3000 if dimension=='the_nether' else 5500
    if opts.first>limit: parser.error('First radius exceeds dimension limit')
    lock=open('.git/chunky-batches.lock','w')
    fcntl.flock(lock,fcntl.LOCK_EX|fcntl.LOCK_NB)
    for radius in range(opts.first,limit+1,500):
        checkrepo()
        print('START',radius,flush=True)
        watch(radius,opts.adopt and radius==opts.first)
        publish(radius)
        command('spark tps')
    print(f'DONE {dimension} {limit//500}/{limit//500}',flush=True)
