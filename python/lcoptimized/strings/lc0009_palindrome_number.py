"""LC 9 · Palindrome Number (Easy)                 Java: strings/LC0009_PalindromeNumber.java

Pattern : reverse only the second half; stop when reversed >= remaining.
Optimal : O(log10 n) time, O(1) space. (str(x) == str(x)[::-1] is O(digits) space - the
          problem's follow-up asks you not to convert to a string.)
"""
from __future__ import annotations

from lcoptimized.common.check import is_true


def is_palindrome(x: int) -> bool:
    if x < 0 or (x % 10 == 0 and x != 0):
        return False
    half = 0
    while x > half:
        x, digit = divmod(x, 10)
        half = half * 10 + digit
    return x == half or x == half // 10          # odd digit count: drop the middle digit


def main() -> None:
    is_true(is_palindrome(121))
    is_true(not is_palindrome(-121))
    is_true(not is_palindrome(10))
    is_true(is_palindrome(0))
    is_true(is_palindrome(1221))
    is_true(not is_palindrome(2**31 - 1))


if __name__ == "__main__":
    main()
