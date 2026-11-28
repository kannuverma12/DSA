"""LC 139 · Word Break (Medium)                    Java: dp/LC0139_WordBreak.java

Pattern : ok[i] = s[:i] can be segmented; ok[i] |= ok[j] and s[j:i] in words, only for
          i - j <= longest word.
Optimal : O(n * L) substring checks (each O(L) to hash). A trie walk from each reachable
          start avoids re-hashing: O(n * L) character steps - useful when the dictionary is huge.
"""
from __future__ import annotations

from lcoptimized.common.check import is_true


def word_break(s: str, word_dict: list[str]) -> bool:
    words = set(word_dict)
    max_len = max(map(len, words), default=0)
    ok = [True] + [False] * len(s)
    for i in range(1, len(s) + 1):
        ok[i] = any(ok[j] and s[j:i] in words for j in range(max(0, i - max_len), i))
    return ok[-1]


def word_break_trie(s: str, word_dict: list[str]) -> bool:
    END = "$"
    trie: dict = {}
    for w in word_dict:
        node = trie
        for c in w:
            node = node.setdefault(c, {})
        node[END] = True
    ok = [True] + [False] * len(s)
    for start in range(len(s)):
        if not ok[start]:
            continue
        node = trie
        for i in range(start, len(s)):
            node = node.get(s[i])
            if node is None:
                break
            if END in node:
                ok[i + 1] = True
    return ok[-1]


def main() -> None:
    for fn in (word_break, word_break_trie):
        is_true(fn("leetcode", ["leet", "code"]))
        is_true(fn("applepenapple", ["apple", "pen"]))
        is_true(not fn("catsandog", ["cats", "dog", "sand", "and", "cat"]))


if __name__ == "__main__":
    main()
