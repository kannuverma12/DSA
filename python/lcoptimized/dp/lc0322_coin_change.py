"""LC 322 · Coin Change + LC 518 · Coin Change II   Java: dp/LC0322_CoinChange.java

322 : unbounded knapsack, dp[v] = 1 + min over coins dp[v - c]. O(V * k).
518 : count combinations - COINS in the outer loop so each multiset is counted once
      (amounts outside counts ordered sequences, which is LC 377).
Greedy only works for canonical coin systems - counterexample {1, 3, 4}, target 6.
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def coin_change(coins: list[int], amount: int) -> int:
    impossible = amount + 1
    dp = [0] + [impossible] * amount
    for v in range(1, amount + 1):
        for c in coins:
            if c <= v and dp[v - c] + 1 < dp[v]:
                dp[v] = dp[v - c] + 1
    return -1 if dp[amount] > amount else dp[amount]


def change(amount: int, coins: list[int]) -> int:
    ways = [1] + [0] * amount
    for c in coins:
        for v in range(c, amount + 1):
            ways[v] += ways[v - c]
    return ways[amount]


def main() -> None:
    eq(coin_change([9, 6, 5, 1], 11), 2)
    eq(coin_change([1, 2, 5], 11), 3)
    eq(coin_change([2], 3), -1)
    eq(coin_change([1], 0), 0)
    eq(coin_change([1, 3, 4], 6), 2)
    eq(change(5, [1, 2, 5]), 4)


if __name__ == "__main__":
    main()
