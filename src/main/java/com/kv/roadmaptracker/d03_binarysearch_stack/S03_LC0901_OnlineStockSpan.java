package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Stretch 3 of 3

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * =====================================================================================
 * Q227 | LeetCode 901 - Online Stock Span   [Medium]
 * Topics: Stack, Design, Monotonic Stack, Data Stream
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 901 - Online Stock Span)
 *   https://leetcode.com/problems/online-stock-span/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Design an algorithm that collects daily price quotes for some stock and returns the span of that stock's price for the
 *   current day.
 *
 *   The span of the stock's price in one day is the maximum number of consecutive days (starting from that day and going
 *   backward) for which the stock price was less than or equal to the price of that day.
 *
 *   - For example, if the prices of the stock in the last four days are [7,2,1,2] and the price of the stock today is 2,
 *     then the span of today is 4 because starting from today, the price of the stock was less than or equal to 2 for 4
 *     consecutive days.
 *
 *   - Also, if the prices of the stock in the last four days is [7,34,1,2] and the price of the stock today is 8, then the
 *     span of today is 3 because starting from today, the price of the stock was less than or equal 8 for 3 consecutive
 *     days.
 *
 *   Implement the StockSpanner class:
 *
 *   - StockSpanner() Initializes the object of the class.
 *   - int next(int price) Returns the span of the stock's price given that today's price is price.
 *
 *   Example 1:
 *
 *   Input
 *   ["StockSpanner", "next", "next", "next", "next", "next", "next", "next"]
 *   [[], [100], [80], [60], [70], [60], [75], [85]]
 *   Output
 *   [null, 1, 1, 1, 2, 1, 4, 6]
 *
 *   Explanation
 *   StockSpanner stockSpanner = new StockSpanner();
 *   stockSpanner.next(100); // return 1
 *   stockSpanner.next(80);  // return 1
 *   stockSpanner.next(60);  // return 1
 *   stockSpanner.next(70);  // return 2
 *   stockSpanner.next(60);  // return 1
 *   stockSpanner.next(75);  // return 4, because the last 4 prices (including today's price of 75) were less than or equal
 *   to today's price.
 *   stockSpanner.next(85);  // return 6
 *
 *   Constraints:
 *
 *   - 1 <= price <= 10^5
 *   - At most 10^4 calls will be made to next.
 *
 * PROBLEM
 *   StockSpanner.next(price) returns the SPAN of today's price: the number of CONSECUTIVE days ending today (including
 *   today) whose price was LESS THAN OR EQUAL to today's price. Prices arrive one at a time (online).
 *   100, 80, 60, 70, 60, 75, 85  ->  1, 1, 1, 2, 1, 4, 6
 *
 * STEP 1: RECOGNISE THE PATTERN  -- "previous GREATER element" with a running answer (Q016 739 / Q197 503 / Q033 84)
 *   Span(today) = today's index - index of the nearest earlier day with a STRICTLY GREATER price. Maintain a monotonic
 *   DECREASING stack of (price, span) pairs; when a new price arrives, pop every entry whose price <= today's and ADD their
 *   spans to today's span (the popped days are all inside today's span). Push (price, span). Amortised O(1) per call.
 *
 * STEP 2: EDGE CASES
 *   - the first price -> span 1 ; equal prices count (<=) ; strictly increasing -> span grows with the day number
 *   - strictly decreasing -> every span is 1 ; one huge price swallowing the whole stack
 *   - a stack of PAIRS (price, span) - not just prices - so a popped block adds its whole span at once
 */
public class S03_LC0901_OnlineStockSpan {

    interface Spanner { int next(int price); }

    // APPROACH 1: Brute force - keep every price, scan backwards.
    // next O(n)   Space O(n)
    static class BruteForceSpanner implements Spanner {
        private final List<Integer> prices = new ArrayList<>();
        public int next(int price) {
            prices.add(price);
            int span = 0;
            for (int i = prices.size() - 1; i >= 0 && prices.get(i) <= price; i--) span++;
            return span;
        }
    }

    // APPROACH 2 (OPTIMAL): Monotonic stack of (price, span).
    // next amortised O(1)   Space O(n)
    static class StackSpanner implements Spanner {
        private final Deque<int[]> st = new ArrayDeque<>();                       // {price, span}, prices strictly decreasing from bottom to top
        public int next(int price) {
            int span = 1;
            while (!st.isEmpty() && st.peek()[0] <= price) span += st.pop()[1];
            st.push(new int[] {price, span});
            return span;
        }
    }

    // APPROACH 3: Stack of INDICES + the day counter: span = today - index of the previous greater price.
    // next amortised O(1)   Space O(n)
    static class IndexStackSpanner implements Spanner {
        private final Deque<int[]> st = new ArrayDeque<>();                       // {price, day index}
        private int day = -1;
        public int next(int price) {
            day++;
            while (!st.isEmpty() && st.peek()[0] <= price) st.pop();
            int span = st.isEmpty() ? day + 1 : day - st.peek()[1];
            st.push(new int[] {price, day});
            return span;
        }
    }

    /*
     * TIPS & TRICKS
     *  - "How many previous consecutive values are <= current" => monotonic stack; store a RUN LENGTH with each element so a
     *    pop contributes its whole span (compare with storing only indices).
     *  - Online / streaming => the stack IS the state; each element is pushed and popped once => amortised O(1).
     *  - The span formula via indices: today - (index of previous greater) with a sentinel of -1 when none.
     *  - Related: Q016 739 Daily Temperatures, Q197 503, Q033 84, Q039 1944, 2289, 1019 Next Greater Node In Linked List,
     *    155 Min Stack (Q087), 716 Max Stack.
     */

    public static void main(String[] args) {
        int[] prices = {100, 80, 60, 70, 60, 75, 85};
        int[] e = {1, 1, 1, 2, 1, 4, 6};
        for (Spanner s : new Spanner[] {new BruteForceSpanner(), new StackSpanner(), new IndexStackSpanner()})
            for (int i = 0; i < prices.length; i++) ck(e[i], s.next(prices[i]));
        Random rnd = new Random(3);
        for (int round = 0; round < 200; round++) {
            Spanner a = new BruteForceSpanner(), b = new StackSpanner(), c = new IndexStackSpanner();
            for (int i = 0; i < 200; i++) { int p = 1 + rnd.nextInt(20); int x = a.next(p); ck(x, b.next(p)); ck(x, c.next(p)); }
        }
        Spanner inc = new StackSpanner();
        for (int i = 1; i <= 1000; i++) ck(i, inc.next(i));                       // strictly increasing: span = day number
        Spanner dec = new StackSpanner();
        for (int i = 1000; i >= 1; i--) ck(1, dec.next(i));                       // strictly decreasing: always 1
        System.out.println("LC 901: all approaches passed");
    }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
