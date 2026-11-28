"""LC 93 · Restore IP Addresses (Medium)           Java: backtracking/LC0093_RestoreIpAddresses.java

Pattern : 4-level backtracking over segment lengths 1..3; prune when the remaining characters
          can't fit the remaining segments (1..3 chars each). No leading zeros, value <= 255.
Complexity: at most 3^4 = 81 leaves -> O(1) for valid-length input.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def restore_ip_addresses(s: str) -> list[str]:
    out: list[str] = []
    parts: list[str] = []

    def dfs(pos: int) -> None:
        remaining = len(s) - pos
        segs_left = 4 - len(parts)
        if segs_left == 0:
            if remaining == 0:
                out.append(".".join(parts))
            return
        if not segs_left <= remaining <= 3 * segs_left:
            return
        for length in range(1, 4):
            seg = s[pos:pos + length]
            if len(seg) < length or (length > 1 and seg[0] == "0") or int(seg) > 255:
                break
            parts.append(seg)
            dfs(pos + length)
            parts.pop()
    dfs(0)
    return out


def main() -> None:
    eq(restore_ip_addresses("25525511135"), ["255.255.11.135", "255.255.111.35"])
    eq(restore_ip_addresses("0000"), ["0.0.0.0"])
    eq(restore_ip_addresses("101023"), ["1.0.10.23", "1.0.102.3", "10.1.0.23", "10.10.2.3", "101.0.2.3"])
    eq(restore_ip_addresses("10026249"),
       ["10.0.26.249", "100.2.6.249", "100.2.62.49", "100.26.2.49", "100.26.24.9"])


if __name__ == "__main__":
    main()
