package com.kv.roadmaptracker.d09_backtracking_dp;

// ROADMAP: Day 9 · Backtracking, DP introduction · Core 6 of 8

/**
 * =====================================================================================
 * Q096 | LeetCode 79 - Word Search   [Medium]
 * Topics: Array, String, Backtracking, DFS, Matrix
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 79 - Word Search)
 *   https://leetcode.com/problems/word-search/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given an m x n grid of characters board and a string word, return true if word exists in the grid.
 *
 *   The word can be constructed from letters of sequentially adjacent cells, where adjacent cells are horizontally or
 *   vertically neighboring. The same letter cell may not be used more than once.
 *
 *   Example 1:
 *
 *   [image on LeetCode]
 *
 *   Input: board = [["A","B","C","E"],["S","F","C","S"],["A","D","E","E"]], word = "ABCCED"
 *   Output: true
 *
 *   Example 2:
 *
 *   [image on LeetCode]
 *
 *   Input: board = [["A","B","C","E"],["S","F","C","S"],["A","D","E","E"]], word = "SEE"
 *   Output: true
 *
 *   Example 3:
 *
 *   [image on LeetCode]
 *
 *   Input: board = [["A","B","C","E"],["S","F","C","S"],["A","D","E","E"]], word = "ABCB"
 *   Output: false
 *
 *   Constraints:
 *
 *   - m == board.length
 *   - n = board[i].length
 *   - 1 <= m, n <= 6
 *   - 1 <= word.length <= 15
 *   - board and word consists of only lowercase and uppercase English letters.
 *
 *   Follow up: Could you use search pruning to make your solution faster with a larger board?
 *
 * PROBLEM
 *   Does `word` exist in the board as a path of ADJACENT (4-directional) cells where each cell is used at
 *   most once?   board=[["A","B","C","E"],["S","F","C","S"],["A","D","E","E"]], "ABCCED" -> true
 *
 * STEP 1: RECOGNISE THE PATTERN  -- GRID BACKTRACKING (DFS with undo)
 *   For every cell equal to word[0] launch a DFS that matches word[idx] and recurses into 4 neighbours.
 *   Because a cell may not be reused on the SAME path but may be reused on a different one, the visited
 *   mark must be UNDONE when returning (that is what makes it backtracking, not plain flood fill).
 *   Trick: mark visited IN PLACE by overwriting the cell with '#', then restore the original character.
 *
 * STEP 2: EDGE CASES
 *   - word longer than R*C cells -> false immediately
 *   - single cell board ; word of length 1
 *   - reuse of a cell inside one path ("ABCB" on the board above -> false)
 *   - exponential worst case on boards like AAAA...AB with word AAAA...AC -> add pruning
 */
public class C06_LC0079_WordSearch {

    private static final int[][] D = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};

    // APPROACH 1: Backtracking with a separate visited matrix.
    // Time O(R*C * 3^L)   Space O(R*C + L)
    static boolean visitedMatrix(char[][] b, String w) {
        boolean[][] seen = new boolean[b.length][b[0].length];
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++)
                if (dfs(b, w, 0, r, c, seen)) return true;
        return false;
    }

    private static boolean dfs(char[][] b, String w, int i, int r, int c, boolean[][] seen) {
        if (i == w.length()) return true;
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || seen[r][c] || b[r][c] != w.charAt(i)) return false;
        seen[r][c] = true;
        for (int[] d : D) {
            if (dfs(b, w, i + 1, r + d[0], c + d[1], seen)) { 
                seen[r][c] = false; 
                return true; 
            }
        }
        seen[r][c] = false;                                                    // backtrack
        return false;
    }

    // APPROACH 2 (standard answer): In-place marking with '#', no extra memory.
    // Time O(R*C * 3^L)   Space O(L) recursion
    static boolean inPlace(char[][] board, String w) {
        char[][] b = copy(board);
        for (int r = 0; r < b.length; r++)
            for (int c = 0; c < b[0].length; c++)
                if (search(b, w, 0, r, c)) return true;
        return false;
    }

    private static boolean search(char[][] b, String w, int i, int r, int c) {
        if (i == w.length()) return true;
        if (r < 0 || c < 0 || r >= b.length || c >= b[0].length || b[r][c] != w.charAt(i)) return false;
        char saved = b[r][c];
        b[r][c] = '#';                                                          // mark
        boolean found = search(b, w, i + 1, r + 1, c) || search(b, w, i + 1, r - 1, c)
            || search(b, w, i + 1, r, c + 1) || search(b, w, i + 1, r, c - 1);
        b[r][c] = saved;                                                        // un-mark
        return found;
    }

    // APPROACH 3 (OPTIMISED): in-place DFS + pruning. (1) quick reject if the board lacks enough of any
    // letter; (2) search the word REVERSED when its last letter is rarer than its first (fewer starts).
    // Time: same worst case, far faster on adversarial tests   Space O(L)
    static boolean pruned(char[][] board, String word) {
        int R = board.length, C = board[0].length;
        if (word.length() > R * C) return false;
        int[] cnt = new int[128];
        for (char[] row : board) for (char ch : row) cnt[ch]++;
        int[] need = new int[128];
        for (char ch : word.toCharArray()) if (++need[ch] > cnt[ch]) return false;       // not enough letters
        String w = cnt[word.charAt(0)] > cnt[word.charAt(word.length() - 1)] ? new StringBuilder(word).reverse().toString() : word;
        char[][] b = copy(board);
        for (int r = 0; r < R; r++) for (int c = 0; c < C; c++) if (search(b, w, 0, r, c)) return true;
        return false;
    }

    private static char[][] copy(char[][] src) {
        char[][] c = new char[src.length][];
        for (int i = 0; i < src.length; i++) c[i] = src[i].clone();
        return c;
    }

    /*
     * TIPS & TRICKS
     *  - Grid path without reusing a cell => DFS + mark + UNMARK. (Flood fill - Q015 - never unmarks.)
     *  - In-place marking (overwrite with '#') avoids the visited matrix; always restore.
     *  - Pruning ideas: letter-frequency check, search from the rarer end, early exit on first success.
     *  - Many words at once (212 Word Search II) => build a TRIE and DFS once, pruning dead trie branches.
     *  - Related: 212, 130, 200, 51 N-Queens, 37 Sudoku, 980 Unique Paths III, 1219 Path with Maximum Gold.
     */

    private static char[][] grid(String... rows) {
        char[][] g = new char[rows.length][];
        for (int i = 0; i < rows.length; i++) g[i] = rows[i].toCharArray();
        return g;
    }

    public static void main(String[] args) {
        char[][] board = grid("ABCE", "SFCS", "ADEE");
        String[] words = {"ABCCED", "SEE", "ABCB", "A", "ABCESEEEFS", "ABCESEEEFSX", "SFCSEEDA", "FCE", "XYZ"};
        boolean[] e = {true, true, false, true, false, false, true, true, false};
        for (int i = 0; i < words.length; i++) {
            ck("visitedMatrix", e[i], visitedMatrix(board, words[i]));
            ck("inPlace", e[i], inPlace(board, words[i]));
            ck("pruned", e[i], pruned(board, words[i]));
        }
        char[][] single = grid("A");
        ck("single true", true, inPlace(single, "A"));
        ck("single false", false, inPlace(single, "AA"));
        char[][] adversarial = grid("AAAAAAAAAA", "AAAAAAAAAA", "AAAAAAAAAA", "AAAAAAAAAB");
        ck("adversarial", false, pruned(adversarial, "AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAC"));      // quick reject by frequency
        System.out.println("LC 79: all approaches passed");
    }

    private static void ck(String n, boolean e, boolean g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
