"""Disjoint Set Union (Union-Find) template  [NEW]   Java: graphs/UnionFind.java

Path halving + union by size -> amortised O(alpha(n)) per operation (effectively constant).
Use it when edges arrive ONLINE (LC 305), for connectivity while merging (LC 721, 1202), MST
(Kruskal), or cycle detection in undirected graphs (LC 684). No deletions - for offline
deletions, reverse time and add edges instead (LC 803).
"""
from __future__ import annotations

from lcoptimized.common.check import eq, is_true


class UnionFind:
    def __init__(self, n: int) -> None:
        self.parent = list(range(n))
        self.size = [1] * n
        self.components = n

    def find(self, x: int) -> int:
        parent = self.parent
        while parent[x] != x:
            parent[x] = parent[parent[x]]            # path halving (iterative: no recursion limit)
            x = parent[x]
        return x

    def union(self, a: int, b: int) -> bool:
        """Returns False if a and b were already connected (the edge closes a cycle)."""
        ra, rb = self.find(a), self.find(b)
        if ra == rb:
            return False
        if self.size[ra] < self.size[rb]:
            ra, rb = rb, ra
        self.parent[rb] = ra
        self.size[ra] += self.size[rb]
        self.components -= 1
        return True

    def connected(self, a: int, b: int) -> bool:
        return self.find(a) == self.find(b)

    def size_of(self, x: int) -> int:
        return self.size[self.find(x)]


def main() -> None:
    uf = UnionFind(6)
    is_true(uf.union(0, 1))
    is_true(uf.union(1, 2))
    is_true(not uf.union(0, 2))
    is_true(uf.connected(0, 2))
    is_true(not uf.connected(0, 3))
    eq(uf.components, 4)
    eq(uf.size_of(2), 3)


if __name__ == "__main__":
    main()
