package com.kv.roadmaptracker.d03_binarysearch_stack;

// ROADMAP: Day 3 · Binary search on the answer, stacks · Core 4 of 8

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q053 | LeetCode 150 - Evaluate Reverse Polish Notation   [Medium]
 * Topics: Array, Math, Stack
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 150 - Evaluate Reverse Polish Notation)
 *   https://leetcode.com/problems/evaluate-reverse-polish-notation/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given an array of strings tokens that represents an arithmetic expression in a Reverse Polish Notation.
 *
 *   Evaluate the expression. Return an integer that represents the value of the expression.
 *
 *   Note that:
 *
 *   - The valid operators are '+', '-', '*', and '/'.
 *   - Each operand may be an integer or another expression.
 *   - The division between two integers always truncates toward zero.
 *   - There will not be any division by zero.
 *   - The input represents a valid arithmetic expression in a reverse polish notation.
 *   - The answer and all the intermediate calculations can be represented in a 32-bit integer.
 *
 *   Example 1:
 *
 *   Input: tokens = ["2","1","+","3","*"]
 *   Output: 9
 *   Explanation: ((2 + 1) * 3) = 9
 *
 *   Example 2:
 *
 *   Input: tokens = ["4","13","5","/","+"]
 *   Output: 6
 *   Explanation: (4 + (13 / 5)) = 6
 *
 *   Example 3:
 *
 *   Input: tokens = ["10","6","9","3","+","-11","*","/","*","17","+","5","+"]
 *   Output: 22
 *   Explanation: ((10 * (6 / ((9 + 3) * -11))) + 17) + 5
 *   = ((10 * (6 / (12 * -11))) + 17) + 5
 *   = ((10 * (6 / -132)) + 17) + 5
 *   = ((10 * 0) + 17) + 5
 *   = (0 + 17) + 5
 *   = 17 + 5
 *   = 22
 *
 *   Constraints:
 *
 *   - 1 <= tokens.length <= 10^4
 *   - tokens[i] is either an operator: "+", "-", "*", or "/", or an integer in the range [-200, 200].
 *
 * PROBLEM
 *   Evaluate an arithmetic expression in postfix notation. Operators + - * / ; division TRUNCATES
 *   toward zero. ["2","1","+","3","*"] -> (2 + 1) * 3 = 9
 *   ["4","13","5","/","+"] -> 4 + (13 / 5) = 6
 *
 * STEP 1: RECOGNISE THE PATTERN
 *   Postfix = "operands first, operator after". A STACK evaluates it directly:
 *     number   -> push
 *     operator -> pop b (right operand) THEN a (left operand), push (a op b)
 *   Order of the pops matters for - and / (a op b, not b op a).
 *
 * STEP 2: EDGE CASES
 *   - negative numbers as tokens ("-11" is a number, "-" is an operator: compare the whole token)
 *   - integer division truncation (Java's / already truncates toward zero) - Python would floor!
 *   - single token expression ; result/intermediate fits 32-bit by problem statement
 *   - division by zero does not occur
 */
public class C04_LC0150_EvaluateReversePolishNotation {

    private static boolean isOperator(String t) {
        return t.length() == 1 && "+-*/".indexOf(t.charAt(0)) >= 0;
    }

    private static int apply(String op, int a, int b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            default:  return a / b;
        }
    }

    // APPROACH 1 (OPTIMAL, canonical): Stack of operands.
    // Time O(n)   Space O(n)
    static int stack(String[] tokens) {
        Deque<Integer> st = new ArrayDeque<>();
        for (String t : tokens) {
            if (isOperator(t)) {
                int b = st.pop(), a = st.pop();
                st.push(apply(t, a, b));
            } else st.push(Integer.parseInt(t));
        }
        return st.pop();
    }

    // APPROACH 2: Same with an int[] used as a stack (faster, no boxing).
    // Time O(n)   Space O(n)
    static int arrayStack(String[] tokens) {
        int[] st = new int[tokens.length];
        int top = 0;
        for (String t : tokens) {
            if (isOperator(t)) {
                int b = st[--top], a = st[--top];
                st[top++] = apply(t, a, b);
            } else st[top++] = Integer.parseInt(t);
        }
        return st[0];
    }

    // APPROACH 3: Recursion from the END - the last token is the root operator of an expression tree.
    // Time O(n)   Space O(n) recursion depth
    static int recursive(String[] tokens) { return eval(tokens, new int[] {tokens.length - 1}); }

    private static int eval(String[] tokens, int[] pos) {
        String t = tokens[pos[0]--];
        if (!isOperator(t)) return Integer.parseInt(t);
        int b = eval(tokens, pos);       // right operand sits closest to the operator
        int a = eval(tokens, pos);
        return apply(t, a, b);
    }

    /*
     * TIPS & TRICKS
     *  - Postfix evaluation = stack; infix evaluation = two stacks / shunting-yard (224, 227, 772).
     *  - Pop RIGHT operand first. A common bug: swapping a and b -> wrong for "-" and "/".
     *  - Token check: `t.length() == 1 && isOperator`, since "-11" starts with '-'.
     *  - Related: 224 Basic Calculator, 227 II, 772 III, 394 Decode String, 20 Valid Parentheses,
     *    155 Min Stack, 736 Parse Lisp Expression, 3749 Evaluate Valid Expressions.
     */

    public static void main(String[] args) {
        String[][] t = {
            {"2", "1", "+", "3", "*"}, {"4", "13", "5", "/", "+"},
            {"10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"}, {"3"}, {"-7", "2", "/"}, {"7", "-2", "/"}, {"5", "1", "2", "+", "4", "*", "+", "3", "-"},
            {"2", "3", "-"}
        };
        int[] e = {9, 6, 22, 3, -3, -3, 14, -1};
        for (int i = 0; i < t.length; i++) {
            ck("stack", e[i], stack(t[i]));
            ck("arrayStack", e[i], arrayStack(t[i]));
            ck("recursive", e[i], recursive(t[i]));
        }
        System.out.println("LC 150: all approaches passed");
    }

    private static void ck(String n, int e, int g) { if (e != g) throw new AssertionError(n + " expected " + e + " got " + g); }
}
