"""LC 30 · Substring with Concatenation of All Words (Hard)
                                                  Java: slidingwindow/LC0030_SubstringWithConcatenationOfAllWords.java

Pattern : `L` independent sliding windows (one per offset mod word length), stepping one word
          at a time; shrink from the left when a word exceeds its required count.
Optimal : O(n * L) time, O(#words) space.
"""
from __future__ import annotations

from collections import Counter

from lcoptimized.common.check import eq, eq_unordered


def find_substring(s: str, words: list[str]) -> list[int]:
    if not words:
        return []
    size, total = len(words[0]), len(words)
    need = Counter(words)
    res = []
    for offset in range(size):
        window: Counter[str] = Counter()
        left = offset
        count = 0
        for right in range(offset, len(s) - size + 1, size):
            w = s[right:right + size]
            if w not in need:
                window.clear()
                count, left = 0, right + size
                continue
            window[w] += 1
            count += 1
            while window[w] > need[w]:
                window[s[left:left + size]] -= 1
                left += size
                count -= 1
            if count == total:
                res.append(left)
    return res


def main() -> None:
    eq_unordered(find_substring("barfoothefoobarman", ["foo", "bar"]), [0, 9])
    eq(find_substring("wordgoodgoodgoodbestword", ["word", "good", "best", "word"]), [])
    eq_unordered(find_substring("barfoofoobarthefoobarman", ["bar", "foo", "the"]), [6, 9, 12])


if __name__ == "__main__":
    main()
