"""LC 273 · Integer to English Words (Hard)        Java: strings/LC0273_IntegerToEnglishWords.java

Pattern : chunks of 3 digits (thousand/million/billion), one helper for n < 1000.
          The Indian system (crore/lakh) reuses the same helper with different units.
Optimal : O(number of digits).
"""
from __future__ import annotations

from lcoptimized.common.check import eq

BELOW_20 = ["", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
            "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen",
            "Eighteen", "Nineteen"]
TENS = ["", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"]
INTERNATIONAL = [(10**9, "Billion"), (10**6, "Million"), (10**3, "Thousand")]
INDIAN = [(10**7, "Crore"), (10**5, "Lakh"), (10**3, "Thousand")]


def _below_1000(n: int) -> list[str]:
    words = []
    if n >= 100:
        words += [BELOW_20[n // 100], "Hundred"]
        n %= 100
    if n >= 20:
        words.append(TENS[n // 10])
        n %= 10
    if n:
        words.append(BELOW_20[n])
    return words


def _spell(num: int, units: list[tuple[int, str]]) -> list[str]:
    words = []
    for unit, name in units:
        if num >= unit:
            chunk, num = divmod(num, unit)
            # An Indian crore count can exceed 999 -> spell it with the same system.
            words += (_below_1000(chunk) if chunk < 1000 else _spell(chunk, units)) + [name]
    return words + _below_1000(num)


def number_to_words(num: int) -> str:
    return " ".join(_spell(num, INTERNATIONAL)) if num else "Zero"


def number_to_words_indian(num: int) -> str:
    return " ".join(_spell(num, INDIAN)) if num else "Zero"


def main() -> None:
    eq(number_to_words(123), "One Hundred Twenty Three")
    eq(number_to_words(12345), "Twelve Thousand Three Hundred Forty Five")
    eq(number_to_words(1234567891), "One Billion Two Hundred Thirty Four Million Five Hundred "
                                    "Sixty Seven Thousand Eight Hundred Ninety One")
    eq(number_to_words(1000010), "One Million Ten")
    eq(number_to_words(0), "Zero")
    eq(number_to_words_indian(10120000), "One Crore One Lakh Twenty Thousand")
    eq(number_to_words_indian(12345678901), "One Thousand Two Hundred Thirty Four Crore Fifty Six "
                                            "Lakh Seventy Eight Thousand Nine Hundred One")


if __name__ == "__main__":
    main()
