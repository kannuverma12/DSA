"""LC 410 · Split Array Largest Sum (Hard)  [NEW]   Java: binarysearch/LC0410_SplitArrayLargestSum.java

Pattern : binary search on the ANSWER. Feasibility is monotone (if cap S works, any S' > S
          works); binary search S in [max(nums), sum(nums)], checking greedily in O(n).
Optimal : O(n log(sum)) time, O(1) space. (DP is O(k n^2) - mention, then improve.)
Same template: Koko Eating Bananas (875), Ship Packages (1011), Magnetic Force (1552, maximise).
"""
from __future__ import annotations

from lcoptimized.common.check import eq


def split_array(nums: list[int], k: int) -> int:
    def parts_needed(cap: int) -> int:
        parts, cur = 1, 0
        for x in nums:
            if cur + x > cap:
                parts, cur = parts + 1, 0
            cur += x
        return parts

    lo, hi = max(nums), sum(nums)
    while lo < hi:
        mid = (lo + hi) // 2
        if parts_needed(mid) <= k:
            hi = mid                 # feasible: try smaller
        else:
            lo = mid + 1
    return lo


def main() -> None:
    eq(split_array([7, 2, 5, 10, 8], 2), 18)
    eq(split_array([1, 2, 3, 4, 5], 2), 9)
    eq(split_array([1, 4, 4], 3), 4)


if __name__ == "__main__":
    main()
