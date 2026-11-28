"""LC 399 · Evaluate Division (Medium)  [NEW]      Java: graphs/LC0399_EvaluateDivision.java

Weighted union-find: each variable stores its ratio to its root, value(x) = weight[x] * value(root).
x / y = weight[x] / weight[y] if they share a root, else -1.
Complexity: ~O((E + Q) * alpha). BFS per query is O(Q * (V + E)).
Follow-up: best currency conversion / arbitrage -> log-transform, Bellman-Ford negative cycle.
"""
from __future__ import annotations

from lcoptimized.common.check import near


class _WeightedDSU:
    def __init__(self) -> None:
        self.parent: dict[str, str] = {}
        self.weight: dict[str, float] = {}           # x = weight[x] * parent[x]

    def add(self, x: str) -> None:
        if x not in self.parent:
            self.parent[x], self.weight[x] = x, 1.0

    def find(self, x: str) -> str:
        p = self.parent[x]
        if p != x:
            root = self.find(p)
            self.weight[x] *= self.weight[p]
            self.parent[x] = root
        return self.parent[x]

    def union(self, a: str, b: str, ratio: float) -> None:   # a / b = ratio
        self.add(a)
        self.add(b)
        ra, rb = self.find(a), self.find(b)
        if ra != rb:
            self.parent[ra] = rb
            self.weight[ra] = ratio * self.weight[b] / self.weight[a]


def calc_equation(equations: list[list[str]], values: list[float], queries: list[list[str]]) -> list[float]:
    dsu = _WeightedDSU()
    for (a, b), v in zip(equations, values):
        dsu.union(a, b, v)
    out = []
    for x, y in queries:
        if x not in dsu.parent or y not in dsu.parent or dsu.find(x) != dsu.find(y):
            out.append(-1.0)
        else:
            out.append(dsu.weight[x] / dsu.weight[y])
    return out


def main() -> None:
    got = calc_equation([["a", "b"], ["b", "c"]], [2.0, 3.0],
                        [["a", "c"], ["b", "a"], ["a", "e"], ["a", "a"], ["x", "x"]])
    for g, e in zip(got, [6.0, 0.5, -1.0, 1.0, -1.0]):
        near(g, e)


if __name__ == "__main__":
    main()
