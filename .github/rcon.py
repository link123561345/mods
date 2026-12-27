import socket, struct, sys
s = socket.create_connection(("127.0.0.1", 25575), 10)
def send(kind, text):
    body = struct.pack("<ii", 1, kind) + text.encode() + b"\0\0"
    s.sendall(struct.pack("<i", len(body)) + body)
    size = struct.unpack("<i", s.recv(4))[0]
    data = b""
    while len(data) < size: data += s.recv(size - len(data))
    return data[8:-2].decode()
send(3, "smoke")
print(">", sys.argv[1], "\n ", send(2, sys.argv[1]))
