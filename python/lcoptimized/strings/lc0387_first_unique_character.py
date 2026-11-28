"""LC 387 · First Unique Character (Easy)          Java: strings/LC0387_FirstUniqueCharacter.java

Pattern : count, then the first index with count 1.
Optimal : O(n) time, O(alphabet) space.
Follow-up (common at Google): characters arrive as a STREAM; answer "first unique so far" after
each one -> ordered set of currently-unique chars. In Python a dict keeps insertion order, so
it serves as a LinkedHashSet: O(1) add/remove, first key via next(iter(d)).
"""
from __future__ import annotations

from collections import Counter

from lcoptimized.common.check import eq


def first_uniq_char(s: str) -> int:
    count = Counter(s)
    return next((i for i, c in enumerate(s) if count[c] == 1), -1)


def first_unique_in_stream(stream: str) -> str:
    unique: dict[str, None] = {}
    seen: set[str] = set()
    out = []
    for c in stream:
        if c not in seen:
            seen.add(c)
            unique[c] = None
        else:
            unique.pop(c, None)
        out.append(next(iter(unique), "#"))
    return "".join(out)


def main() -> None:
    eq(first_uniq_char("leetcode"), 0)
    eq(first_uniq_char("loveleetcode"), 2)
    eq(first_uniq_char("aabb"), -1)
    eq(first_unique_in_stream("aabc"), "a#bb")


if __name__ == "__main__":
    main()
