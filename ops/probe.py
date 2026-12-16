"""Check the local Java status response and rejection of a non-member."""
import socket, json, uuid, zlib, io
def var(n):
    return bytes([n]) if n<128 else bytes([128|(n&127)])+var(n>>7)
def read(f):
    n=0
    for shift in range(0,35,7):
        b=f.read(1)[0]
        n|=(b&127)<<shift
        if b<128:return n
    raise ValueError()
def frame(b):return var(len(b))+b
def connect(proto,state,request):
    s=socket.create_connection(('127.0.0.1',25565),timeout=8)
    s.sendall(frame(b'\0'+var(proto)+frame(b'localhost')+b'\x63\xdd'+var(state))+frame(b'\0'+request))
    return s.makefile('rb')
def packet(f):return io.BytesIO(f.read(read(f)))
f=connect(0,1,b'')
p=packet(f)
assert read(p)==0
d=json.loads(p.read(read(p)))
print(d['version'],d['players']['max'])
assert '26.3' in d['version']['name'] and d['players']['max']==10
f=connect(d['version']['protocol'],2,frame(b'LocalProbe')+uuid.uuid4().bytes)
p=packet(f)
kind=read(p)
if kind==3:
    p=packet(f)
    if read(p):p=io.BytesIO(zlib.decompress(p.read()))
    kind=read(p)
reason=p.read(220)
print("Login packet",kind,reason)
assert kind==0 and b"Only registered users" in reason
