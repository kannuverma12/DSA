package com.kv.roadmaptracker.d04_heap_intervals;

// ROADMAP: Day 4 · Heap, intervals, linked-list basics · Core 9 of 9

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * LeetCode 295 - Find Median from Data Stream   [Hard]
 * Topics: Two Pointers, Design, Sorting, Heap (Priority Queue), Data Stream
 * =====================================================================================
 *
 * STATEMENT  (paraphrased - official text: https://leetcode.com/problems/find-median-from-data-stream/)
 *   Design MedianFinder:
 *     addNum(num)   - add an integer from the stream
 *     findMedian()  - median of all numbers so far (mean of the two middle ones if the count is even)
 *   Up to 5*10^4 calls; findMedian is only called when at least one number exists.
 *     add 1, add 2 -> 1.5 ; add 3 -> 2.0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- TWO HEAPS
 *   Split the numbers into a LOWER half and an UPPER half. The median only needs the largest
 *   of the lower half and the smallest of the upper half -> a max-heap and a min-heap.
 *   Invariants:  every lo <= every hi ;  lo.size() == hi.size() or lo.size() == hi.size() + 1.
 *   add: push into lo, move lo's max to hi (keeps order), and if hi grew bigger move one back.
 *
 * EDGE CASES
 *   - duplicates and negatives: heaps don't care
 *   - integer overflow in (a + b) / 2 for big values: use (a + b) / 2.0 with long or double
 *
 * TIPS
 *   - Follow-ups: values in [0,100] -> counting array; 99% in [0,100] -> counts + two outlier lists.
 *   - Sliding Window Median (LC 480) = two heaps + lazy deletion.
 */
public class C09_LC0295_FindMedianFromDataStream {

    /** Approach 1 - keep a sorted list, binary-insert. add O(n), median O(1). */
    static class SortedList {
        List<Integer> a = new ArrayList<>();
        void addNum(int x) {
            int i = Collections.binarySearch(a, x);
            a.add(i < 0 ? -(i + 1) : i, x);
        }
        double findMedian() {
            int n = a.size();
            return n % 2 == 1 ? a.get(n / 2) : ((long) a.get(n / 2 - 1) + a.get(n / 2)) / 2.0;
        }
    }

    /** Approach 2 - two heaps (optimal). add O(log n), median O(1). */
    static class MedianFinder {
        private final PriorityQueue<Integer> lo = new PriorityQueue<>(Collections.reverseOrder()); // max-heap
        private final PriorityQueue<Integer> hi = new PriorityQueue<>();                            // min-heap

        void addNum(int x) {
            lo.offer(x);
            hi.offer(lo.poll());                       // largest of the low half moves up
            if (hi.size() > lo.size()) lo.offer(hi.poll());
        }

        double findMedian() {
            return lo.size() > hi.size() ? lo.peek() : ((long) lo.peek() + hi.peek()) / 2.0;
        }
    }

    public static void main(String[] args) {
        MedianFinder m = new MedianFinder();
        m.addNum(1); m.addNum(2);
        if (m.findMedian() != 1.5) throw new AssertionError("1.5");
        m.addNum(3);
        if (m.findMedian() != 2.0) throw new AssertionError("2.0");

        Random rnd = new Random(6);
        for (int round = 0; round < 300; round++) {
            MedianFinder a = new MedianFinder(); SortedList b = new SortedList();
            for (int i = 0; i < 50; i++) {
                int x = rnd.nextInt(2001) - 1000;
                a.addNum(x); b.addNum(x);
                if (a.findMedian() != b.findMedian()) throw new AssertionError("mismatch");
            }
        }
        MedianFinder big = new MedianFinder();
        big.addNum(Integer.MAX_VALUE); big.addNum(Integer.MAX_VALUE);
        if (big.findMedian() != Integer.MAX_VALUE) throw new AssertionError("overflow");
        System.out.println("LC 295: all approaches passed");
    }
}
