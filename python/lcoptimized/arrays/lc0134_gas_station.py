"""LC 134 · Gas Station (Medium)                    Java: arrays/LC0134_GasStation.java

Pattern : greedy with proof - if the tank goes negative between s and i, no station in [s, i]
          can be the start; jump to i+1. A start exists iff sum(gas) >= sum(cost).
Optimal : O(n) time, O(1) space. The proof is what's graded.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def can_complete_circuit(gas: list[int], cost: list[int]) -> int:
    total = tank = start = 0
    for i, (g, c) in enumerate(zip(gas, cost)):
        total += g - c
        tank += g - c
        if tank < 0:
            start, tank = i + 1, 0
    return start if total >= 0 else -1


def main() -> None:
    eq(can_complete_circuit([1, 2, 3, 4, 5], [3, 4, 5, 1, 2]), 3)
    eq(can_complete_circuit([2, 3, 4], [3, 4, 3]), -1)


if __name__ == "__main__":
    main()
