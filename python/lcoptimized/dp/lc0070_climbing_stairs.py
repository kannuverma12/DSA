"""LC 70 · Climbing Stairs + ways with steps {1,2,3}   Java: dp/LC0070_ClimbingStairs.java

Pattern : ways(n) = sum of ways(n - s) over allowed steps s; keep a rolling window.
Optimal : O(n * |steps|) time.
Follow-up: n = 10^18 (mod p) -> the recurrence is linear, so raise its k x k companion matrix
           to the n-th power: O(k^3 log n). Implemented for {1,2,3}.
"""
from __future__ import annotations

from lcoptimized.common.check import eq

Matrix = list[list[int]]


def climb_stairs(n: int) -> int:
    a, b = 1, 1
    for _ in range(n - 1):
        a, b = b, a + b
    return b


def ways(n: int, steps: list[int]) -> int:
    dp = [1] + [0] * n
    for i in range(1, n + 1):
        dp[i] = sum(dp[i - s] for s in steps if s <= i)
    return dp[n]


def _mul(a: Matrix, b: Matrix, mod: int) -> Matrix:
    return [[sum(a[i][t] * b[t][j] for t in range(len(b))) % mod for j in range(len(b[0]))]
            for i in range(len(a))]


def tribonacci_ways_mod(n: int, mod: int) -> int:
    m: Matrix = [[1, 1, 1], [1, 0, 0], [0, 1, 0]]
    r: Matrix = [[1, 0, 0], [0, 1, 0], [0, 0, 1]]
    while n:
        if n & 1:
            r = _mul(r, m, mod)
        m = _mul(m, m, mod)
        n >>= 1
    return r[0][0]


def main() -> None:
    eq(climb_stairs(2), 2)
    eq(climb_stairs(5), 8)
    eq(ways(4, [1, 2, 3]), 7)
    eq(ways(10, [1, 2, 3]), 274)
    eq(tribonacci_ways_mod(10, 10**9 + 7), 274)
    eq(tribonacci_ways_mod(50, 10**9 + 7), ways(50, [1, 2, 3]) % (10**9 + 7))


if __name__ == "__main__":
    main()
