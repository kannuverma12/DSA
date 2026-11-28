"""LC 49 · Group Anagrams (Medium)                 Java: strings/LC0049_GroupAnagrams.java

Pattern : canonical key -> bucket. Key = tuple of 26 counts (O(L)) or "".join(sorted(s)) (O(L log L)).
Optimal : O(N * L) with count keys.
Follow-up: billions of strings -> MapReduce keyed by the same canonical key.
"""
from __future__ import annotations

from collections import defaultdict

from lcoptimized.common.check import eq_unordered


def group_anagrams(strs: list[str]) -> list[list[str]]:
    groups: defaultdict[tuple[int, ...], list[str]] = defaultdict(list)
    for s in strs:
        count = [0] * 26
        for c in s:
            count[ord(c) - 97] += 1
        groups[tuple(count)].append(s)
    return list(groups.values())


def main() -> None:
    groups = [sorted(g) for g in group_anagrams(["eat", "tea", "tan", "ate", "nat", "bat"])]
    eq_unordered(groups, [["ate", "eat", "tea"], ["nat", "tan"], ["bat"]])


if __name__ == "__main__":
    main()
