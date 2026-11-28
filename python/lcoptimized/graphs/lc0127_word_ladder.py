"""LC 127 · Word Ladder (Hard)                     Java: graphs/LC0127_WordLadder.java

Pattern : bidirectional BFS - always expand the smaller frontier; stop when frontiers touch.
          Neighbours come from changing one letter (26 * L candidates per word).
Complexity: O(N * L * 26) worst case; bidirectional explores ~2 * b^(d/2) instead of b^d.
Note    : endWord must be in the list, otherwise the answer is 0. Copy the list into a set -
          never mutate the caller's collection.
Follow-ups: all shortest paths (LC 126) -> BFS building a parent DAG, then DFS back.
"""
from __future__ import annotations

from string import ascii_lowercase

from lcoptimized.common.check import eq


def ladder_length(begin: str, end: str, word_list: list[str]) -> int:
    words = set(word_list)
    if end not in words:
        return 0
    words -= {begin, end}
    front, back = {begin}, {end}
    steps = 2
    while front:
        if len(front) > len(back):
            front, back = back, front
        nxt = set()
        for word in front:
            for i in range(len(word)):
                prefix, suffix = word[:i], word[i + 1:]
                for c in ascii_lowercase:
                    candidate = prefix + c + suffix
                    if candidate in back:
                        return steps
                    if candidate in words:
                        words.remove(candidate)          # remove == mark visited
                        nxt.add(candidate)
        front = nxt
        steps += 1
    return 0


def main() -> None:
    eq(ladder_length("hit", "cog", ["hot", "dot", "dog", "lot", "log", "cog"]), 5)
    eq(ladder_length("hit", "cog", ["hot", "dot", "dog", "lot", "log"]), 0)
    eq(ladder_length("a", "c", ["a", "b", "c"]), 2)


if __name__ == "__main__":
    main()
