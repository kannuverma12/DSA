"""Warm-up string problems                         Java: strings/EasyStringOps.java
  LC 709  · To Lower Case - ASCII upper/lower differ only in bit 5 (c | 32).
  LC 1119 · Remove Vowels - one pass with a set lookup.
Python  : str.lower() / str.translate() are the production answers.
"""
from __future__ import annotations

from lcoptimized.common.check import eq

VOWELS = frozenset("aeiouAEIOU")


def to_lower_case(s: str) -> str:
    return "".join(chr(ord(c) | 32) if "A" <= c <= "Z" else c for c in s)


def remove_vowels(s: str) -> str:
    return "".join(c for c in s if c not in VOWELS)


def main() -> None:
    eq(to_lower_case("KaRaN-42"), "karan-42")
    eq(remove_vowels("leetcodeisacommunityforcoders"), "ltcdscmmntyfrcdrs")
    eq(remove_vowels("AEIOU"), "")


if __name__ == "__main__":
    main()
