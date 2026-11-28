"""LC 208 · Implement Trie (Medium)                Java: design/LC0208_Trie.java

Dict-of-children trie: works for any alphabet; insert/search/starts_with are O(L).
prefix_count supports the usual follow-up (autocomplete ranking / "how many words start with").
Python  : a list of 26 children is rarely faster in Python than a dict - dicts are the idiom.
          __slots__ keeps per-node memory down.
Follow-ups: top-3 autocomplete per prefix, delete with pruning, radix trie, Word Search II (212).
"""
from __future__ import annotations

from typing import Optional

from lcoptimized.common.check import eq, is_true


class _Node:
    __slots__ = ("children", "is_word", "prefix_count")

    def __init__(self) -> None:
        self.children: dict[str, _Node] = {}
        self.is_word = False
        self.prefix_count = 0


class Trie:
    def __init__(self) -> None:
        self.root = _Node()

    def insert(self, word: str) -> None:
        if self.search(word):
            return                                   # keep prefix counts exact on duplicates
        node = self.root
        node.prefix_count += 1
        for c in word:
            node = node.children.setdefault(c, _Node())
            node.prefix_count += 1
        node.is_word = True

    def search(self, word: str) -> bool:
        node = self._walk(word)
        return node is not None and node.is_word

    def starts_with(self, prefix: str) -> bool:
        return self._walk(prefix) is not None

    def prefix_count(self, prefix: str) -> int:
        node = self._walk(prefix)
        return node.prefix_count if node else 0

    def _walk(self, s: str) -> Optional[_Node]:
        node = self.root
        for c in s:
            node = node.children.get(c)
            if node is None:
                return None
        return node


def main() -> None:
    t = Trie()
    t.insert("apple")
    is_true(t.search("apple"))
    is_true(not t.search("app"))
    is_true(t.starts_with("app"))
    is_true(t.starts_with(""))
    t.insert("app")
    t.insert("app")
    is_true(t.search("app"))
    eq(t.prefix_count("ap"), 2)
    eq(t.prefix_count("b"), 0)
    t.insert("héllo")
    is_true(t.search("héllo"))


if __name__ == "__main__":
    main()
