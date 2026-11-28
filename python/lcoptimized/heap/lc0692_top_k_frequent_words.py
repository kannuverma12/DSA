"""LC 692 · Top K Frequent Words + top-k words in a large file   Java: heap/LC0692_TopKFrequentWords.java

Count once (Counter), then keep a size-k heap of the strongest candidates.
Ordering: higher count first, then alphabetical. heapq.nsmallest with key (-count, word) does
exactly this in O(U log k). The file version streams any text iterator once (constant memory
beyond the counts) - don't build per-line counts and push them into the heap.
Follow-ups (common at Google): bigger than RAM -> hash-partition words into files, top-k each,
merge; distributed -> MapReduce + global merge; unbounded stream, approximate OK -> Count-Min
Sketch + heap, or Misra-Gries / Space-Saving heavy hitters.
"""
from __future__ import annotations

import heapq
import io
import re
from collections import Counter
from typing import Iterable

from lcoptimized.common.check import eq

TOKEN = re.compile(r"[a-z0-9']+")


def top_k_frequent(words: list[str], k: int) -> list[str]:
    return _top_k(Counter(words), k)


def top_k_from_lines(lines: Iterable[str], k: int) -> list[str]:
    count: Counter[str] = Counter()
    for line in lines:
        count.update(TOKEN.findall(line.lower()))
    return _top_k(count, k)


def _top_k(count: Counter[str], k: int) -> list[str]:
    return [w for w, _ in heapq.nsmallest(k, count.items(), key=lambda e: (-e[1], e[0]))]


def main() -> None:
    eq(top_k_frequent(["i", "love", "leetcode", "i", "love", "coding"], 2), ["i", "love"])
    eq(top_k_frequent(["the", "day", "is", "sunny", "the", "the", "the", "sunny", "is", "is"], 4),
       ["the", "is", "sunny", "day"])
    text = "Coding is great\nSearch Engine are engine\nGoogle is nice search engine\nBing is also a nice engine"
    eq(top_k_from_lines(io.StringIO(text), 3), ["engine", "is", "nice"])


if __name__ == "__main__":
    main()
