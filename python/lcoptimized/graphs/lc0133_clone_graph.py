"""LC 133 · Clone Graph (Medium)                   Java: graphs/LC0133_CloneGraph.java

Pattern : BFS with an old -> new dict that doubles as the visited set; create each clone the
          first time its original is SEEN.
Optimal : O(V + E).
"""
from __future__ import annotations

from collections import deque
from typing import Optional

from lcoptimized.common.check import is_true


class Node:
    def __init__(self, val: int) -> None:
        self.val = val
        self.neighbors: list[Node] = []


def clone_graph(node: Optional[Node]) -> Optional[Node]:
    if node is None:
        return None
    copies = {node: Node(node.val)}
    queue = deque([node])
    while queue:
        cur = queue.popleft()
        for nb in cur.neighbors:
            if nb not in copies:
                copies[nb] = Node(nb.val)
                queue.append(nb)
            copies[cur].neighbors.append(copies[nb])
    return copies[node]


def main() -> None:
    n = {i: Node(i) for i in range(1, 5)}
    for a, b in ((1, 2), (2, 3), (3, 4), (4, 1)):
        n[a].neighbors.append(n[b])
        n[b].neighbors.append(n[a])
    c = clone_graph(n[1])
    is_true(c is not n[1] and c.val == 1 and len(c.neighbors) == 2)
    c2 = c.neighbors[0]
    is_true(c2 is not n[2] and c2.val == 2 and c2.neighbors[0] is c)


if __name__ == "__main__":
    main()
