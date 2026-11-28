package com.kv.roadmaptracker.d12_greedy_bits_math;

// ROADMAP: Day 12 · Greedy, bits, math, matrix · Stretch 3 of 12

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/**
 * =====================================================================================
 * Q231 | LeetCode 421 - Maximum XOR of Two Numbers in an Array   [Medium]
 * Topics: Array, Hash Table, Bit Manipulation, Trie
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 421 - Maximum XOR of Two Numbers in an Array)
 *   https://leetcode.com/problems/maximum-xor-of-two-numbers-in-an-array/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an integer array nums, return the maximum result of nums[i] XOR nums[j], where 0 <= i <= j < n.
 *
 *   Example 1:
 *
 *   Input: nums = [3,10,5,25,2,8]
 *   Output: 28
 *   Explanation: The maximum result is 5 XOR 25 = 28.
 *
 *   Example 2:
 *
 *   Input: nums = [14,70,53,83,49,91,36,80,92,51,66,70]
 *   Output: 127
 *
 *   Constraints:
 *
 *   - 1 <= nums.length <= 2 * 10^5
 *   - 0 <= nums[i] <= 2^31 - 1
 *
 * PROBLEM
 *   Return the maximum value of nums[i] XOR nums[j] over all pairs (i, j).
 *   [3,10,5,25,2,8] -> 28 (5 XOR 25)      [14,70,53,83,49,91,36,80,92,51,66,70] -> 127      [0] -> 0
 *
 * STEP 1: RECOGNISE THE PATTERN  -- build the answer BIT BY BIT from the most significant bit (greedy), two ways
 *   XOR is maximised by making the HIGH bits 1 first (a higher bit outweighs all lower bits together). So:
 *     (a) TRIE of the binary representations (32 levels): for each number walk the trie choosing, at every bit, the
 *         OPPOSITE child if it exists (that bit of the XOR becomes 1), otherwise the same child.  O(32 n)
 *     (b) HASHSET of PREFIXES: for bit b from high to low try to extend the answer with bit b set: candidate = ans | 1<<b.
 *         It is achievable iff there exist two prefixes p, q (the top bits of two numbers) with p ^ q == candidate; test
 *         with  prefixSet.contains(candidate ^ p)  for each prefix p.  O(32 n)
 *   Brute force is the O(n^2) pair loop.
 *
 * STEP 2: EDGE CASES
 *   - n = 1 -> 0 (a number XOR itself) ; all equal values -> 0 ; zeros
 *   - values up to 2^31 - 1: use 31 bit levels (bits 30..0), shifts with >>>, not >>
 *   - the trie must be queried for each number AFTER (or while) inserting - pairing a number with itself gives 0, harmless
 */
public class S03_LC0421_MaximumXOROfTwoNumbersInAnArray {

    // APPROACH 1: Brute force - every pair.
    // Time O(n^2)   Space O(1)
    static int bruteForce(int[] a) {
        int best = 0;
        for (int i = 0; i < a.length; i++) for (int j = i + 1; j < a.length; j++) best = Math.max(best, a[i] ^ a[j]);
        return best;
    }

    // APPROACH 2: Greedy bit by bit with a HashSet of prefixes.
    // Time O(31 n)   Space O(n)
    static int prefixHashSet(int[] a) {
        int ans = 0;
        for (int bit = 30; bit >= 0; bit--) {
            Set<Integer> prefixes = new HashSet<>();
            for (int x : a) prefixes.add(x >>> bit);                              // keep only the top (31 - bit) bits
            int candidate = (ans << 1) | 1;                                       // try to make this bit of the answer 1
            boolean found = false;
            for (int p : prefixes) if (prefixes.contains(candidate ^ p)) { found = true; break; }
            ans = found ? candidate : ans << 1;
        }
        return ans;
    }

    // APPROACH 3 (OPTIMAL): Binary trie - walk the opposite branch whenever possible.
    // Time O(31 n)   Space O(31 n)
    private static final class Node { Node[] child = new Node[2]; }

    static int trie(int[] a) {
        Node root = new Node();
        for (int x : a) {
            Node cur = root;
            for (int bit = 30; bit >= 0; bit--) {
                int b = x >>> bit & 1;
                if (cur.child[b] == null) cur.child[b] = new Node();
                cur = cur.child[b];
            }
        }
        int best = 0;
        for (int x : a) {
            Node cur = root;
            int xor = 0;
            for (int bit = 30; bit >= 0; bit--) {
                int want = (x >>> bit & 1) ^ 1;                                   // the bit that makes this XOR bit 1
                if (cur.child[want] != null) { xor |= 1 << bit; cur = cur.child[want]; }
                else cur = cur.child[want ^ 1];
            }
            best = Math.max(best, xor);
        }
        return best;
    }

    /*
     * TIPS & TRICKS
     *  - "Maximise XOR" => greedy from the HIGHEST bit; use the opposite bit when available. A binary TRIE or a set of
     *    prefixes implements "is there a number whose top bits are X?" in O(1) per bit.
     *  - Prefix trick: a ^ b == c  <=>  a == b ^ c  - to test the candidate answer c look up (candidate ^ prefix) in the set.
     *  - Queries with a limit ("max XOR with x among values <= m", 1707) => offline sort + trie.
     *  - Related: Q184 3644 (AND), Q215 2897 (bit counts), 1738 Find Kth Largest XOR Coordinate, 1803, 1938, 2935.
     */

    public static void main(String[] args) {
        int[][] t = {{3, 10, 5, 25, 2, 8}, {14, 70, 53, 83, 49, 91, 36, 80, 92, 51, 66, 70}, {0}, {5, 5}, {1, 2, 3}, {Integer.MAX_VALUE, 0}, {8, 10, 2}, {1073741824, 1073741823}};
        int[] e = {28, 127, 0, 0, 3, Integer.MAX_VALUE, 10, 2147483647};
        for (int i = 0; i < t.length; i++) {
            ck("bruteForce", e[i], bruteForce(t[i]));
            ck("prefixHashSet", e[i], prefixHashSet(t[i]));
            ck("trie", e[i], trie(t[i]));
        }
        Random rnd = new Random(77);
        for (int it = 0; it < 500; it++) {
            int[] a = new int[1 + rnd.nextInt(30)];
            for (int i = 0; i < a.length; i++) a[i] = rnd.nextInt(Integer.MAX_VALUE);
            int b = bruteForce(a);
            ck("random prefix", b, prefixHashSet(a));
            ck("random trie", b, trie(a));
        }
        System.out.println("LC 421: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
