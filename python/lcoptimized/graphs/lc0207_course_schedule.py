"""LC 207 · Course Schedule + LC 210 · Course Schedule II  [NEW]   Java: graphs/LC0207_CourseSchedule.java

Kahn's algorithm: repeatedly take nodes with in-degree 0; if fewer than n come out, there's a
cycle. O(V + E). DFS 3-colouring is the alternative (grey -> grey edge = cycle).
Follow-ups: minimum semesters = number of BFS levels (LC 1136); lexicographically smallest
order -> heapq instead of a deque; weighted critical path for build systems.
"""
from __future__ import annotations

from collections import deque

from lcoptimized.common.check import eq, is_true


def find_order(n: int, prerequisites: list[list[int]]) -> list[int]:
    adj: list[list[int]] = [[] for _ in range(n)]
    indegree = [0] * n
    for course, pre in prerequisites:
        adj[pre].append(course)
        indegree[course] += 1
    queue = deque(i for i in range(n) if indegree[i] == 0)
    order = []
    while queue:
        u = queue.popleft()
        order.append(u)
        for v in adj[u]:
            indegree[v] -= 1
            if indegree[v] == 0:
                queue.append(v)
    return order if len(order) == n else []


def can_finish(n: int, prerequisites: list[list[int]]) -> bool:
    return len(find_order(n, prerequisites)) == n


def main() -> None:
    is_true(can_finish(2, [[1, 0]]))
    is_true(not can_finish(2, [[1, 0], [0, 1]]))
    eq(find_order(4, [[1, 0], [2, 0], [3, 1], [3, 2]]), [0, 1, 2, 3])
    eq(find_order(1, []), [0])


if __name__ == "__main__":
    main()
