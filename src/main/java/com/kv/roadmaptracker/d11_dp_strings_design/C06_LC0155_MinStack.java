package com.kv.roadmaptracker.d11_dp_strings_design;

// ROADMAP: Day 11 · DP on strings, LIS, design · Core 6 of 7

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * =====================================================================================
 * Q087 | LeetCode 155 - Min Stack   [Medium]
 * Topics: Stack, Design
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 155 - Min Stack)
 *   https://leetcode.com/problems/min-stack/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Design a stack that supports push, pop, top, and retrieving the minimum element in constant time.
 *
 *   Implement the MinStack class:
 *
 *   - MinStack() initializes the stack object.
 *   - void push(int value) pushes the element value onto the stack.
 *   - void pop() removes the element on the top of the stack.
 *   - int top() gets the top element of the stack.
 *   - int getMin() retrieves the minimum element in the stack.
 *
 *   You must implement a solution with O(1) time complexity for each function.
 *
 *   Example 1:
 *
 *   Input
 *   ["MinStack","push","push","push","getMin","pop","top","getMin"]
 *   [[],[-2],[0],[-3],[],[],[],[]]
 *
 *   Output
 *   [null,null,null,null,-3,null,0,-2]
 *
 *   Explanation
 *   MinStack minStack = new MinStack();
 *   minStack.push(-2);
 *   minStack.push(0);
 *   minStack.push(-3);
 *   minStack.getMin(); // return -3
 *   minStack.pop();
 *   minStack.top();    // return 0
 *   minStack.getMin(); // return -2
 *
 *   Constraints:
 *
 *   - -2^31 <= val <= 2^31 - 1
 *   - Methods pop, top and getMin operations will always be called on non-empty stacks.
 *   - At most 3 * 10^4 calls will be made to push, pop, top, and getMin.
 *
 * PROBLEM
 *   Design a stack supporting push, pop, top and getMin - each in O(1).
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   The minimum of a stack depends only on the elements BELOW and including the top, so it can be stored
 *   per stack level: "min so far" is a property of the prefix, and popping simply reveals the previous
 *   prefix's minimum. Three ways to carry that information:
 *     (a) a parallel MIN STACK (push to it when the new value <= current min)
 *     (b) store PAIRS (value, minSoFar) in one stack
 *     (c) store only the DIFFERENCE (value - minBeforePush) in one stack - O(1) extra values, but tricky
 *   The scan-for-min version (O(n)) is the baseline to beat.
 *
 * STEP 2: EDGE CASES
 *   - duplicates of the minimum: push to the min stack on `<=`, not `<` (else pop breaks the min)
 *   - pop/top/getMin only called on a non-empty stack (per the problem)
 *   - overflow with the difference trick -> use long
 */
public class C06_LC0155_MinStack {

    interface MinStackLike { void push(int v); void pop(); int top(); int getMin(); }

    // APPROACH 1: Single stack, getMin scans everything.
    // push/pop/top O(1), getMin O(n)
    static class ScanMinStack implements MinStackLike {
        private final List<Integer> list = new ArrayList<>();
        public void push(int v) { list.add(v); }
        public void pop() { list.remove(list.size() - 1); }
        public int top() { return list.get(list.size() - 1); }
        public int getMin() { int m = Integer.MAX_VALUE; for (int x : list) m = Math.min(m, x); return m; }
    }

    // APPROACH 2: Two stacks - values and a monotone stack of minima (push on <=).
    // all O(1)   Space O(n)
    static class TwoStacks implements MinStackLike {
        private final Deque<Integer> st = new ArrayDeque<>(), mins = new ArrayDeque<>();
        public void push(int v) { st.push(v); if (mins.isEmpty() || v <= mins.peek()) mins.push(v); }
        public void pop() { if (st.pop().equals(mins.peek())) mins.pop(); }   // equals(): compare values, not references
        public int top() { return st.peek(); }
        public int getMin() { return mins.peek(); }
    }

    // APPROACH 3: One stack of pairs {value, minSoFar}.
    // all O(1)   Space O(n)
    static class PairStack implements MinStackLike {
        private final Deque<int[]> st = new ArrayDeque<>();
        public void push(int v) { st.push(new int[] {v, st.isEmpty() ? v : Math.min(v, st.peek()[1])}); }
        public void pop() { st.pop(); }
        public int top() { return st.peek()[0]; }
        public int getMin() { return st.peek()[1]; }
    }

    // APPROACH 4 (space trick): store differences (v - previousMin); decode on top/pop.
    // If a value is a new minimum, the stored diff is NEGATIVE - a flag that min must be restored on pop.
    // all O(1)   Space O(n) longs but no second structure
    static class EncodedStack implements MinStackLike {
        private final Deque<Long> st = new ArrayDeque<>();
        private long min;
        public void push(int v) {
            if (st.isEmpty()) { st.push(0L); min = v; return; }
            st.push((long) v - min);
            if (v < min) min = v;
        }
        public void pop() {
            long diff = st.pop();
            if (diff < 0) min = min - diff;                  // previous min = current min - diff
        }
        public int top() { long diff = st.peek(); return (int) (diff > 0 ? min + diff : min); }
        public int getMin() { return (int) min; }
    }

    /*
     * TIPS & TRICKS
     *  - "O(1) aggregate on a stack/queue" => store the aggregate AS OF each level (prefix property).
     *  - Duplicates: `<=` when pushing minima; compare with equals() for Integer objects (cache issues
     *    beyond +/-127 with ==).
     *  - Same idea: max stack (716), stack with increment (1381), queue via two stacks (232),
     *    min queue via monotonic deque (239), frequency stack (895).
     *  - Related: 20, 150, 232, 225, 716, 895, 946, 1472.
     */

    public static void main(String[] args) {
        MinStackLike s = new TwoStacks();                         // the canonical LeetCode script
        s.push(-2); s.push(0); s.push(-3);
        ck(-3, s.getMin()); s.pop(); ck(0, s.top()); ck(-2, s.getMin());

        Random rnd = new Random(42);
        for (int round = 0; round < 200; round++) {
            MinStackLike[] impls = {new ScanMinStack(), new TwoStacks(), new PairStack(), new EncodedStack()};
            int size = 0;
            for (int step = 0; step < 300; step++) {
                if (size == 0 || rnd.nextInt(3) != 0) {
                    int v = rnd.nextInt(11) - 5;                     // many duplicates on purpose
                    if (rnd.nextInt(50) == 0) v = rnd.nextBoolean() ? Integer.MAX_VALUE : Integer.MIN_VALUE;
                    for (MinStackLike m : impls) m.push(v);
                    size++;
                } else { for (MinStackLike m : impls) m.pop(); size--; }
                if (size > 0)
                    for (MinStackLike m : impls) {
                        ck(impls[0].top(), m.top());
                        ck(impls[0].getMin(), m.getMin());
                    }
            }
        }
        System.out.println("LC 155: all approaches passed");
    }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
