"""LC 200 · Number of Islands + LC 305 · Number of Islands II  [NEW]
                                                  Java: graphs/LC0200_NumberOfIslands.java

LC 200 : flood fill from each unvisited '1'. O(mn). Iterative (recursion limit!).
LC 305 : land added cell by cell; report the count after each addition. Re-running BFS is
         O(k * mn); Union-Find makes each addition ~O(1). This "static -> online" escalation
         is typical at Google.
"""
from __future__ import annotations

from lcoptimized.common.check import eq
from lcoptimized.graphs.union_find import UnionFind

DIRS = ((1, 0), (-1, 0), (0, 1), (0, -1))


def num_islands(grid: list[list[str]]) -> int:
    m, n = len(grid), len(grid[0])
    islands = 0
    for r in range(m):
        for c in range(n):
            if grid[r][c] != "1":
                continue
            islands += 1
            grid[r][c] = "0"
            stack = [(r, c)]
            while stack:
                cr, cc = stack.pop()
                for dr, dc in DIRS:
                    nr, nc = cr + dr, cc + dc
                    if 0 <= nr < m and 0 <= nc < n and grid[nr][nc] == "1":
                        grid[nr][nc] = "0"
                        stack.append((nr, nc))
    return islands


def num_islands2(m: int, n: int, positions: list[list[int]]) -> list[int]:
    uf = UnionFind(m * n)
    land = [False] * (m * n)
    islands, out = 0, []
    for r, c in positions:
        cell = r * n + c
        if not land[cell]:
            land[cell] = True
            islands += 1
            for dr, dc in DIRS:
                nr, nc = r + dr, c + dc
                if 0 <= nr < m and 0 <= nc < n and land[nr * n + nc] and uf.union(cell, nr * n + nc):
                    islands -= 1
        out.append(islands)
    return out


def main() -> None:
    eq(num_islands([list("11110"), list("11010"), list("11000"), list("00000")]), 1)
    eq(num_islands([list("11000"), list("11000"), list("00100"), list("00011")]), 3)
    eq(num_islands2(3, 3, [[0, 0], [0, 1], [1, 2], [2, 1], [1, 1], [1, 1]]), [1, 1, 2, 3, 1, 1])


if __name__ == "__main__":
    main()
