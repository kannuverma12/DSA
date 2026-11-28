"""LC 146 · LRU Cache (Medium)  [NEW]              Java: design/LC0146_LRUCache.java

Hash map key -> node + doubly linked list with sentinels (most recent at the front).
get/put O(1). Interviewers usually want this hand-rolled.
Python  : collections.OrderedDict (move_to_end + popitem(last=False)) does it in ~10 lines -
          shown as LRUCacheOrderedDict; mention it, then write the linked list if asked.
          functools.lru_cache is for memoising functions, not a general cache object.
Follow-ups: thread safety (a lock; segmented LRU for contention), LFU (LC 460), TTL expiry,
            distributed caches (consistent hashing).
"""
from __future__ import annotations

from collections import OrderedDict
from typing import Optional

from lcoptimized.common.check import eq


class _Node:
    __slots__ = ("key", "value", "prev", "next")

    def __init__(self, key: int = 0, value: int = 0) -> None:
        self.key, self.value = key, value
        self.prev: Optional[_Node] = None
        self.next: Optional[_Node] = None


class LRUCache:
    def __init__(self, capacity: int) -> None:
        self.capacity = capacity
        self.map: dict[int, _Node] = {}
        self.head, self.tail = _Node(), _Node()
        self.head.next, self.tail.prev = self.tail, self.head

    def get(self, key: int) -> int:
        node = self.map.get(key)
        if node is None:
            return -1
        self._unlink(node)
        self._add_front(node)
        return node.value

    def put(self, key: int, value: int) -> None:
        node = self.map.get(key)
        if node:
            node.value = value
            self._unlink(node)
        else:
            if len(self.map) == self.capacity:
                lru = self.tail.prev
                self._unlink(lru)
                del self.map[lru.key]
            node = self.map[key] = _Node(key, value)
        self._add_front(node)

    @staticmethod
    def _unlink(node: _Node) -> None:
        node.prev.next, node.next.prev = node.next, node.prev

    def _add_front(self, node: _Node) -> None:
        node.prev, node.next = self.head, self.head.next
        self.head.next.prev = node
        self.head.next = node


class LRUCacheOrderedDict:
    def __init__(self, capacity: int) -> None:
        self.capacity = capacity
        self.data: OrderedDict[int, int] = OrderedDict()

    def get(self, key: int) -> int:
        if key not in self.data:
            return -1
        self.data.move_to_end(key)
        return self.data[key]

    def put(self, key: int, value: int) -> None:
        self.data[key] = value
        self.data.move_to_end(key)
        if len(self.data) > self.capacity:
            self.data.popitem(last=False)


def main() -> None:
    for cls in (LRUCache, LRUCacheOrderedDict):
        c = cls(2)
        c.put(1, 1)
        c.put(2, 2)
        eq(c.get(1), 1)
        c.put(3, 3)                          # evicts 2
        eq(c.get(2), -1)
        c.put(4, 4)                          # evicts 1
        eq(c.get(1), -1)
        eq(c.get(3), 3)
        eq(c.get(4), 4)
        c.put(3, 30)                         # update refreshes recency
        c.put(5, 5)                          # evicts 4
        eq(c.get(4), -1)
        eq(c.get(3), 30)


if __name__ == "__main__":
    main()
