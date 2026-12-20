import os
import socket
import struct


def recv_exact(sock, n):
    buf = b""
    while len(buf) < n:
        chunk = sock.recv(n - len(buf))
        if not chunk:
            raise RuntimeError("connection closed")
        buf += chunk
    return buf


class Rcon:
    def __init__(self, host=None, port=None, password=None):
        host = host if host is not None else os.environ.get("SKILLTREE_RCON_HOST", "127.0.0.1")
        port = port if port is not None else int(os.environ.get("SKILLTREE_RCON_PORT", "25575"))
        password = password if password is not None else os.environ.get("SKILLTREE_RCON_PASSWORD", "")
        if not password:
            raise RuntimeError("Set SKILLTREE_RCON_PASSWORD")
        self.sock = socket.create_connection((host, port), timeout=10)
        self.request_id = 0
        self._send(3, password)
        rid, _, _ = self._read()
        if rid == -1:
            raise RuntimeError("auth failed")

    def _send(self, ptype, body):
        self.request_id += 1
        payload = struct.pack("<ii", self.request_id, ptype) + body.encode("utf-8") + b"\x00\x00"
        self.sock.sendall(struct.pack("<i", len(payload)) + payload)

    def _read(self):
        length = struct.unpack("<i", recv_exact(self.sock, 4))[0]
        data = recv_exact(self.sock, length)
        rid, ptype = struct.unpack("<ii", data[:8])
        body = data[8:-2].decode("utf-8", "replace")
        return rid, ptype, body

    def cmd(self, command):
        self._send(2, command)
        _, _, body = self._read()
        return body

    def close(self):
        self.sock.close()
