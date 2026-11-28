"""LC 743 · Network Delay Time (Medium)  [NEW]     Java: graphs/LC0743_NetworkDelayTime.java

Dijkstra with a lazy-deletion heapq: push (dist, node); skip stale entries on pop.
O((V + E) log V). Non-negative weights only.

Pick the right shortest-path tool:
  unweighted -> BFS · {0,1} weights -> 0-1 BFS (deque) · non-negative -> Dijkstra
  negative / at most k hops -> Bellman-Ford (LC 787) · all pairs, small V -> Floyd-Warshall
"""
from __future__ import annotations

import heapq
from collections import defaultdict

from lcoptimized.common.check import eq


def network_delay_time(times: list[list[int]], n: int, k: int) -> int:
    adj: defaultdict[int, list[tuple[int, int]]] = defaultdict(list)
    for u, v, w in times:
        adj[u].append((v, w))
    dist: dict[int, int] = {}
    heap = [(0, k)]
    while heap:
        d, u = heapq.heappop(heap)
        if u in dist:
            continue                                 # stale entry
        dist[u] = d
        for v, w in adj[u]:
            if v not in dist:
                heapq.heappush(heap, (d + w, v))
    return max(dist.values()) if len(dist) == n else -1


def main() -> None:
    eq(network_delay_time([[2, 1, 1], [2, 3, 1], [3, 4, 1]], 4, 2), 2)
    eq(network_delay_time([[1, 2, 1]], 2, 1), 1)
    eq(network_delay_time([[1, 2, 1]], 2, 2), -1)
    eq(network_delay_time([[1, 2, 5], [1, 3, 1], [3, 2, 1]], 3, 1), 2)


if __name__ == "__main__":
    main()
