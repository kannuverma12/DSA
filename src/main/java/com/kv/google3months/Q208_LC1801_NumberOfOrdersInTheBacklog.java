package com.kv.google3months;

import java.util.ArrayList;
import java.util.List;
import java.util.PriorityQueue;
import java.util.Random;

/**
 * =====================================================================================
 * Q208 | LeetCode 1801 - Number of Orders in the Backlog   [Medium]
 * Topics: Array, Heap (Priority Queue), Simulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1801 - Number of Orders in the Backlog)
 *   https://leetcode.com/problems/number-of-orders-in-the-backlog/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a 2D integer array orders, where each orders[i] = [price_i, amount_i, orderType_i] denotes that
 *   amount_i_ orders have been placed of type orderType_i at the price price_i. The orderType_i is:
 *
 *
 *
 *
 *
 *   - 0 if it is a batch of buy orders, or
 *   - 1 if it is a batch of sell orders.
 *
 *
 *
 *   Note that orders[i] represents a batch of amount_i independent orders with the same price and order type. All orders
 *   represented by orders[i] will be placed before all orders represented by orders[i+1] for all valid i.
 *
 *
 *
 *   There is a backlog that consists of orders that have not been executed. The backlog is initially empty. When an order
 *   is placed, the following happens:
 *
 *
 *
 *
 *
 *   - If the order is a buy order, you look at the sell order with the smallest price in the backlog. If that sell order's
 *     price is smaller than or equal to the current buy order's price, they will match and be executed, and that sell
 *     order will be removed from the backlog. Else, the buy order is added to the backlog.
 *
 *   - Vice versa, if the order is a sell order, you look at the buy order with the largest price in the backlog. If that
 *     buy order's price is larger than or equal to the current sell order's price, they will match and be executed, and
 *     that buy order will be removed from the backlog. Else, the sell order is added to the backlog.
 *
 *
 *
 *   Return the total amount of orders in the backlog after placing all the orders from the input. Since this number can be
 *   large, return it modulo 10^9 + 7.
 *
 *
 *
 *
 *
 *   Example 1:
 *
 *
 *   [image on LeetCode]
 *
 *
 *   Input: orders = [[10,5,0],[15,2,1],[25,1,1],[30,4,0]]
 *   Output: 6
 *   Explanation: Here is what happens with the orders:
 *   - 5 orders of type buy with price 10 are placed. There are no sell orders, so the 5 orders are added to the backlog.
 *   - 2 orders of type sell with price 15 are placed. There are no buy orders with prices larger than or equal to 15, so
 *     the 2 orders are added to the backlog.
 *   - 1 order of type sell with price 25 is placed. There are no buy orders with prices larger than or equal to 25 in the
 *     backlog, so this order is added to the backlog.
 *   - 4 orders of type buy with price 30 are placed. The first 2 orders are matched with the 2 sell orders of the least
 *     price, which is 15 and these 2 sell orders are removed from the backlog. The 3rd order is matched with the sell
 *     order of the least price, which is 25 and this sell order is removed from the backlog. Then, there are no more sell
 *     orders in the backlog, so the 4th order is added to the backlog.
 *   Finally, the backlog has 5 buy orders with price 10, and 1 buy order with price 30. So the total number of orders in
 *   the backlog is 6.
 *
 *
 *
 *   Example 2:
 *
 *
 *   [image on LeetCode]
 *
 *
 *   Input: orders = [[7,1000000000,1],[15,3,0],[5,999999995,0],[5,1,1]]
 *   Output: 999999984
 *   Explanation: Here is what happens with the orders:
 *   - 109 orders of type sell with price 7 are placed. There are no buy orders, so the 109 orders are added to the
 *     backlog.
 *   - 3 orders of type buy with price 15 are placed. They are matched with the 3 sell orders with the least price which is
 *     7, and those 3 sell orders are removed from the backlog.
 *   - 999999995 orders of type buy with price 5 are placed. The least price of a sell order is 7, so the 999999995 orders
 *     are added to the backlog.
 *   - 1 order of type sell with price 5 is placed. It is matched with the buy order of the highest price, which is 5, and
 *     that buy order is removed from the backlog.
 *   Finally, the backlog has (1000000000-3) sell orders with price 7, and (999999995-1) buy orders with price 5. So the
 *   total number of orders = 1999999991, which is equal to 999999984 % (109 + 7).
 *
 *
 *
 *
 *
 *   Constraints:
 *
 *
 *
 *
 *
 *   - 1 <= orders.length <= 10^5
 *   - orders[i].length == 3
 *   - 1 <= price_i, amount_i <= 10^9
 *   - orderType_i is either 0 or 1.
 *
 * PROBLEM
 *   orders[i] = [price, amount, type] (type 0 = BUY, 1 = SELL), processed in the given order. A new BUY order matches
 *   SELL orders in the backlog whose price <= buy price, starting with the SMALLEST sell price; a new SELL order matches
 *   BUY orders whose price >= sell price, starting with the LARGEST buy price. Matching consumes amounts; whatever is left
 *   of the new order joins the backlog. Return the TOTAL amount left in the backlog modulo 10^9 + 7.
 *   [[10,5,0],[15,2,1],[25,1,1],[30,4,0]] -> 6
 *
 * STEP 1: RECOGNISE THE PATTERN  -- an order book = TWO HEAPS
 *   buy backlog : MAX-heap by price (the best bid is the highest)     sell backlog : MIN-heap by price (best ask is the lowest)
 *   For an incoming order, while it still has amount AND the best opposite order is compatible (sell.price <= buy.price),
 *   trade min(amounts) and shrink both (pop the opposite order when it is exhausted). If something remains, push it.
 *   Each order is pushed once and popped at most once -> O(n log n).
 *
 * STEP 2: EDGE CASES
 *   - partial fills (the heap top must be MODIFIED, not just polled) ; an incoming order that clears many backlog orders
 *   - amounts up to 10^9 and many orders -> sum in long, reduce modulo at the end
 *   - equal prices are compatible (<= / >=)
 *   - same-price orders in the backlog are fine in any order (the total matched is the same)
 */
public class Q208_LC1801_NumberOfOrdersInTheBacklog {

    private static final long MOD = 1_000_000_007L;

    // APPROACH 1: Brute force - keep plain lists, linearly scan for the best opposite order each time.
    // Time O(n^2)   Space O(n)
    static int bruteForce(int[][] orders) {
        List<long[]> buys = new ArrayList<>(), sells = new ArrayList<>();           // {price, amount}
        for (int[] o : orders) {
            long amount = o[1];
            if (o[2] == 0) {
                while (amount > 0) {
                    int best = -1;
                    for (int i = 0; i < sells.size(); i++) if (best == -1 || sells.get(i)[0] < sells.get(best)[0]) best = i;
                    if (best == -1 || sells.get(best)[0] > o[0]) break;
                    long trade = Math.min(amount, sells.get(best)[1]);
                    amount -= trade;
                    sells.get(best)[1] -= trade;
                    if (sells.get(best)[1] == 0) sells.remove(best);
                }
                if (amount > 0) buys.add(new long[] {o[0], amount});
            } else {
                while (amount > 0) {
                    int best = -1;
                    for (int i = 0; i < buys.size(); i++) if (best == -1 || buys.get(i)[0] > buys.get(best)[0]) best = i;
                    if (best == -1 || buys.get(best)[0] < o[0]) break;
                    long trade = Math.min(amount, buys.get(best)[1]);
                    amount -= trade;
                    buys.get(best)[1] -= trade;
                    if (buys.get(best)[1] == 0) buys.remove(best);
                }
                if (amount > 0) sells.add(new long[] {o[0], amount});
            }
        }
        long total = 0;
        for (long[] b : buys) total += b[1];
        for (long[] s : sells) total += s[1];
        return (int) (total % MOD);
    }

    // APPROACH 2 (OPTIMAL): Two heaps - max-heap of buys, min-heap of sells.
    // Time O(n log n)   Space O(n)
    static int twoHeaps(int[][] orders) {
        PriorityQueue<long[]> buys = new PriorityQueue<>((a, b) -> Long.compare(b[0], a[0]));      // highest price first
        PriorityQueue<long[]> sells = new PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));     // lowest price first
        for (int[] o : orders) {
            long price = o[0], amount = o[1];
            if (o[2] == 0) {                                                     // BUY: match the cheapest sells
                while (amount > 0 && !sells.isEmpty() && sells.peek()[0] <= price) {
                    long[] s = sells.peek();
                    long trade = Math.min(amount, s[1]);
                    amount -= trade;
                    s[1] -= trade;
                    if (s[1] == 0) sells.poll();
                }
                if (amount > 0) buys.add(new long[] {price, amount});
            } else {                                                             // SELL: match the highest buys
                while (amount > 0 && !buys.isEmpty() && buys.peek()[0] >= price) {
                    long[] b = buys.peek();
                    long trade = Math.min(amount, b[1]);
                    amount -= trade;
                    b[1] -= trade;
                    if (b[1] == 0) buys.poll();
                }
                if (amount > 0) sells.add(new long[] {price, amount});
            }
        }
        long total = 0;
        for (long[] b : buys) total += b[1];
        for (long[] s : sells) total += s[1];
        return (int) (total % MOD);
    }

    /*
     * TIPS & TRICKS
     *  - Order book / matching engine => TWO HEAPS (best bid, best ask). Modify the top element's remaining amount in
     *    place (a mutable array entry) and poll it only when it hits zero.
     *  - The loop condition has three parts: incoming amount left, opposite heap non-empty, prices compatible.
     *  - Sum large amounts in long and reduce modulo only at the end (or per addition).
     *  - Related: Q137 1882 Process Tasks Using Servers, Q044 2402, 1834 Single-Threaded CPU, 295 Find Median from Data
     *    Stream (two heaps), 502 IPO, 1705, 2208.
     */

    public static void main(String[] args) {
        int[][][] t = {
            {{10, 5, 0}, {15, 2, 1}, {25, 1, 1}, {30, 4, 0}},
            {{7, 1000000000, 1}, {15, 3, 0}, {5, 999999995, 0}, {5, 1, 1}},
            {{5, 5, 0}, {5, 5, 1}}, {{1, 1, 0}}, {{3, 2, 1}, {4, 1, 0}, {5, 5, 0}}
        };
        int[] e = {6, 999999984, 0, 1, 4};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("twoHeaps", e[i], twoHeaps(t[i]));
        }
        Random rnd = new Random(31);
        for (int it = 0; it < 2000; it++) {
            int[][] o = new int[1 + rnd.nextInt(12)][];
            for (int i = 0; i < o.length; i++) o[i] = new int[] {1 + rnd.nextInt(6), 1 + rnd.nextInt(5), rnd.nextInt(2)};
            ck("random", bruteForce(o), twoHeaps(o));
        }
        System.out.println("LC 1801: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
