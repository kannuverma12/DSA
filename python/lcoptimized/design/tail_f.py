"""`tail -n N` - last N lines of a (possibly huge) file   Java: design/TailF.java

Read BACKWARDS in fixed-size blocks (8 KB), counting b'\\n', until N newlines are seen or the
start is reached; then decode just that suffix once (UTF-8 safe - never decode partial blocks).
Cost: O(bytes in the last N lines) of I/O, independent of file size.
Python  : open in binary mode ('rb') - text mode can't seek to arbitrary byte offsets.
          collections.deque(f, maxlen=n) is the easy O(file size) answer; mention it first.
Follow-up (`tail -f`): remember the size, poll, read from the old size to the new size; handle
truncation/rotation (size shrinks or the inode changes).
"""
from __future__ import annotations

import os
import tempfile

from lcoptimized.common.check import eq

BLOCK = 8192


def last_lines(path: str, n: int) -> list[str]:
    if n <= 0:
        return []
    with open(path, "rb") as f:
        end = f.seek(0, os.SEEK_END)
        if end:
            f.seek(end - 1)
            if f.read(1) == b"\n":
                end -= 1                             # ignore one trailing newline, like tail
        pos, newlines, start = end, 0, 0
        while pos > 0 and not start:
            size = min(BLOCK, pos)
            pos -= size
            f.seek(pos)
            block = f.read(size)
            for i in range(size - 1, -1, -1):
                if block[i] == 0x0A:
                    newlines += 1
                    if newlines == n:
                        start = pos + i + 1
                        break
        f.seek(start)
        text = f.read(end - start).decode("utf-8")
    return text.splitlines() if text else []


def main() -> None:
    lines = [f"line {i}" + (" héllo" if i % 1000 == 0 else "") for i in range(1, 20_001)]
    fd, path = tempfile.mkstemp(suffix=".txt")
    try:
        with os.fdopen(fd, "w", encoding="utf-8") as f:
            f.write("\n".join(lines) + "\n")
        eq(last_lines(path, 3), lines[-3:])
        eq(last_lines(path, 1500), lines[-1500:])
        eq(len(last_lines(path, 50_000)), 20_000)
        with open(path, "w", encoding="utf-8") as f:
            f.write("only")
        eq(last_lines(path, 5), ["only"])
        open(path, "w").close()
        eq(last_lines(path, 5), [])
    finally:
        os.remove(path)


if __name__ == "__main__":
    main()
