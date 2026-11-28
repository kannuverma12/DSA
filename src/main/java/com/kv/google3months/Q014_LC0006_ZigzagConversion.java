package com.kv.google3months;

import java.util.ArrayList;
import java.util.List;

/**
 * =====================================================================================
 * LeetCode 6 - Zigzag Conversion   [Medium]
 * Topics: String, Simulation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 6 - Zigzag Conversion)
 *   https://leetcode.com/problems/zigzag-conversion/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   The string "PAYPALISHIRING" is written in a zigzag pattern on a given number of rows like this: (you may want to
 *   display this pattern in a fixed font for better legibility)
 *
 *   P   A   H   N
 *   A P L S I I G
 *   Y   I   R
 *
 *   And then read line by line: "PAHNAPLSIIGYIR"
 *
 *   Write the code that will take a string and make this conversion given a number of rows:
 *
 *   string convert(string s, int numRows);
 *
 *   Example 1:
 *
 *   Input: s = "PAYPALISHIRING", numRows = 3
 *   Output: "PAHNAPLSIIGYIR"
 *
 *   Example 2:
 *
 *   Input: s = "PAYPALISHIRING", numRows = 4
 *   Output: "PINALSIGYAHRPI"
 *   Explanation:
 *   P     I    N
 *   A   L S  I G
 *   Y A   H R
 *   P     I
 *
 *   Example 3:
 *
 *   Input: s = "A", numRows = 1
 *   Output: "A"
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 1000
 *   - s consists of English letters (lower-case and upper-case), ',' and '.'.
 *   - 1 <= numRows <= 1000
 *
 * PROBLEM
 *   Write s in a zigzag over numRows rows, then read row by row.
 *   "PAYPALISHIRING", 3 ->   P   A   H   N
 *                            A P L S I I G
 *                            Y   I   R
 *   answer "PAHNAPLSIIGYIR"
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   No algorithm - it is SIMULATION. Observe the row index while walking the string:
 *   0,1,2,1,0,1,2,1,0,...  it bounces between the top and bottom rows. So either
 *   (a) simulate the bounce with a direction flag and append to row buffers, or
 *   (b) compute positions arithmetically: cycle length = 2*(numRows-1).
 *
 * STEP 2: EDGE CASES
 *   - numRows == 1 -> return s (cycle length would be 0 -> infinite loop / divide by zero)
 *   - numRows >= s.length() -> s unchanged
 *   - numRows == 2 (pure alternate)
 */
public class Q014_LC0006_ZigzagConversion {

    // APPROACH 1 (EASY TO WRITE): Simulate with one StringBuilder per row and a direction flag.
    // Time O(n)   Space O(n)
    static String simulate(String s, int numRows) {
        if (numRows == 1 || numRows >= s.length()) return s;
        List<StringBuilder> rows = new ArrayList<>();
        for (int i = 0; i < numRows; i++) rows.add(new StringBuilder());
        int row = 0, step = 1;
        for (char c : s.toCharArray()) {
            rows.get(row).append(c);
            if (row == 0) step = 1;
            else if (row == numRows - 1) step = -1;
            row += step;
        }
        StringBuilder out = new StringBuilder();
        for (StringBuilder sb : rows) out.append(sb);
        return out.toString();
    }

    // APPROACH 2 (OPTIMAL space): Visit by row using the cycle arithmetic - no row buffers.
    // cycle = 2*(numRows-1). In row r the characters are at k*cycle + r and, for the middle
    // rows, also at (k+1)*cycle - r (the "diagonal" character).
    // Time O(n)   Space O(1) extra
    static String byCycle(String s, int numRows) {
        if (numRows == 1 || numRows >= s.length()) return s;
        int n = s.length(), cycle = 2 * (numRows - 1);
        StringBuilder out = new StringBuilder(n);
        for (int r = 0; r < numRows; r++) {
            for (int i = r; i < n; i += cycle) {
                out.append(s.charAt(i));
                int diag = i + cycle - 2 * r;
                if (r != 0 && r != numRows - 1 && diag < n) out.append(s.charAt(diag));
            }
        }
        return out.toString();
    }

    /*
     * TIPS & TRICKS
     *  - Matrix-looking string problems are usually index arithmetic. Print the row index
     *    sequence for a small input; the pattern jumps out (0,1,2,1,0,...).
     *  - Direction-flip idiom: `if (row == 0 || row == last) step = -step;`
     *  - Always special-case numRows == 1 (cycle = 0).
     *  - Related: 54 Spiral Matrix, 59 Spiral Matrix II, 48 Rotate Image, 498 Diagonal Traverse.
     */

    public static void main(String[] args) {
        String[] in = {"PAYPALISHIRING", "PAYPALISHIRING", "A", "AB", "ABCDE", "ABCDEFGH"};
        int[] rows = {3, 4, 1, 1, 2, 3};
        String[] e = {"PAHNAPLSIIGYIR", "PINALSIGYAHRPI", "A", "AB", "ACEBD", "AEBDFHCG"};
        for (int i = 0; i < in.length; i++) {
            ck("simulate", e[i], simulate(in[i], rows[i]));
            ck("byCycle", e[i], byCycle(in[i], rows[i]));
        }
        System.out.println("LC 6: all approaches passed");
    }

    private static void ck(String n, String e, String g) { if (!e.equals(g)) throw new AssertionError(n + " expected " + e + " got " + g); }
}
