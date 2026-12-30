import socket,struct,sys
def rcon(cmds,port=25575):
    s=socket.create_connection(("127.0.0.1",port),timeout=60)
    def send(t,b): p=struct.pack("<ii",1,t)+b.encode()+b"\0\0"; s.sendall(struct.pack("<i",len(p))+p)
    def rd():
        n=struct.unpack("<i",s.recv(4))[0]; d=b""
        while len(d)<n: d+=s.recv(n-len(d))
        return d[8:-2].decode("utf8","replace")
    send(3,"test"); rd(); o=[]
    for c in cmds: send(2,c); o.append(rd())
    return o
if __name__=="__main__":
    for c,o in zip(sys.argv[1:],rcon(sys.argv[1:])): print(">",c,"\n ",o[:900])
