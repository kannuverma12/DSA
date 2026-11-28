"""LC 253 · Meeting Rooms II (Medium)  [NEW]       Java: arrays/LC0253_MeetingRoomsII.java

Min rooms = maximum overlap at any instant.
A) Sweep over sorted starts and ends: O(n log n), O(n). Cleanest to code.
B) Min-heap of end times: O(n log n). Also tells you WHICH room is used (room-assignment follow-ups).
Follow-ups: streaming -> difference map + max prefix sum; small integer times -> difference array.
"""
from __future__ import annotations

import heapq

from lcoptimized.common.check import eq


def min_meeting_rooms(intervals: list[list[int]]) -> int:
    starts = sorted(s for s, _ in intervals)
    ends = sorted(e for _, e in intervals)
    rooms = e = 0
    for s in starts:
        if s < ends[e]:
            rooms += 1              # nothing has finished: need a new room
        else:
            e += 1                  # reuse the room freed by the earliest-ending meeting
    return rooms


def min_meeting_rooms_heap(intervals: list[list[int]]) -> int:
    end_times: list[int] = []
    for start, end in sorted(intervals):
        if end_times and end_times[0] <= start:
            heapq.heapreplace(end_times, end)
        else:
            heapq.heappush(end_times, end)
    return len(end_times)


def main() -> None:
    for fn in (min_meeting_rooms, min_meeting_rooms_heap):
        eq(fn([[0, 30], [5, 10], [15, 20]]), 2)
        eq(fn([[7, 10], [2, 4]]), 1)
        eq(fn([[1, 5], [2, 6], [3, 7], [5, 8]]), 3)


if __name__ == "__main__":
    main()
