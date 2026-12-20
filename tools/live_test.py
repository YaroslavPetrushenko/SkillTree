import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from rcon import Rcon

r = Rcon()


def cmd(c):
    out = r.cmd(c)
    print(f"> {c}")
    if out.strip():
        print(f"  {out.strip()}")
    return out


print("=== REGISTERED COMMAND ===")
cmd("help skilltree")

print()
print("=== ADMIN: reload ===")
cmd("skilltree reload")

print()
print("=== ADMIN: give points offline player ===")
cmd("skilltree give TestPlayer fighting 3")
cmd("skilltree give TestPlayer defense 2")

print()
print("=== INFO / RESET ===")
cmd("skilltree reset TestPlayer")

print()
print("=== BAD INPUT (не должно ломать плагин) ===")
cmd("skilltree give TestPlayer nosuchskill 5")
cmd("skilltree give")
cmd("skilltree bogus")

r.close()
