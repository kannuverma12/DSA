"""LC 269 · Alien Dictionary (Hard)  [NEW]        Java: graphs/LC0269_AlienDictionary.java

Edges come from each ADJACENT word pair: the first differing characters c1 -> c2. Then topo-sort
the letters. A cycle, or a word before its own strict prefix ("abc" before "ab"), -> "".
Complexity: O(total characters).
Talking points: only adjacent pairs matter (transitivity); "is the order unique?" -> the queue
never holds more than one letter.
"""
from __future__ import annotations

from collections import deque

from lcoptimized.common.check import eq


def alien_order(words: list[str]) -> str:
    letters = sorted({c for w in words for c in w})
    adj: dict[str, set[str]] = {c: set() for c in letters}
    indegree = dict.fromkeys(letters, 0)
    for a, b in zip(words, words[1:]):
        for x, y in zip(a, b):
            if x != y:
                if y not in adj[x]:
                    adj[x].add(y)
                    indegree[y] += 1
                break
        else:
            if len(a) > len(b):
                return ""                            # "abc" before "ab" is impossible
    queue = deque(c for c in letters if indegree[c] == 0)
    out = []
    while queue:
        u = queue.popleft()
        out.append(u)
        for v in sorted(adj[u]):
            indegree[v] -= 1
            if indegree[v] == 0:
                queue.append(v)
    return "".join(out) if len(out) == len(letters) else ""


def main() -> None:
    eq(alien_order(["wrt", "wrf", "er", "ett", "rftt"]), "wertf")
    eq(alien_order(["z", "x"]), "zx")
    eq(alien_order(["z", "x", "z"]), "")
    eq(alien_order(["abc", "ab"]), "")


if __name__ == "__main__":
    main()
