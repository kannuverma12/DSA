package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

/**
 * =====================================================================================
 * Q105 | LeetCode 772 - Basic Calculator III   [Hard]   (premium problem)
 * Topics: Math, String, Stack, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 772 - Basic Calculator III)
 *   https://leetcode.com/problems/basic-calculator-iii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   (LeetCode Premium - the statement is not publicly viewable; see the PROBLEM summary below.)
 *
 * PROBLEM
 *   Evaluate an expression with non-negative integers, + - * /, parentheses and spaces. Division truncates
 *   toward zero. "1+1" -> 2    "6-4/2" -> 4    "2*(5+5*2)/3+(6/2+8)" -> 21
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the full calculator = precedence + parentheses
 *   Q053 (RPN), LC 224 (+ - and parentheses) and LC 227 (+ - * /) are the building blocks. Three ways to
 *   combine them, all O(n):
 *     (a) RECURSION on parentheses + the "last operator" stack trick of LC 227: a '(' starts a recursive call
 *         that evaluates until its matching ')' and returns ONE number.
 *     (b) TWO STACKS (numbers, operators) with precedence: apply stacked operators of >= precedence before
 *         pushing a new one; '(' blocks, ')' unwinds. (Shunting-yard evaluated on the fly.)
 *     (c) RECURSIVE DESCENT over the grammar:
 *             expr   := term (('+' | '-') term)*
 *             term   := factor (('*' | '/') factor)*
 *             factor := number | '(' expr ')'
 *         Precedence is encoded by the grammar levels - the cleanest to extend (unary minus, ^, functions).
 *
 * STEP 2: EDGE CASES
 *   - spaces anywhere ; multi-digit numbers ; nested parentheses "((2))" ; expression that is a single number
 *   - division truncation toward zero (Java's / does it; negative intermediate results possible via "0-5/2")
 *   - '(' immediately after an operator, ')' at the very end ; deep nesting -> recursion depth
 *   - the "pending operator" must be flushed at the end of the expression AND at every ')'
 */
public class Q105_LC0772_BasicCalculatorIII {

    // APPROACH 1: Recursion on parentheses + "previous operator" stack (LC 227 generalised).
    // Time O(n)   Space O(n)
    static int recursiveStack(String s) { return calc(s, new int[] {0}); }

    private static int calc(String s, int[] pos) {
        Deque<Integer> st = new ArrayDeque<>();
        char op = '+';
        int num = 0;
        while (pos[0] < s.length()) {
            char c = s.charAt(pos[0]++);
            if (Character.isDigit(c)) num = num * 10 + (c - '0');
            else if (c == '(') num = calc(s, pos);                                   // sub-expression -> one number
            if ((!Character.isDigit(c) && c != '(' && c != ' ') || pos[0] == s.length()) {
                switch (op) {
                    case '+': st.push(num); break;
                    case '-': st.push(-num); break;
                    case '*': st.push(st.pop() * num); break;
                    default:  st.push(st.pop() / num); break;
                }
                op = c;
                num = 0;
                if (c == ')') break;                                                 // finished this parenthesised group
            }
        }
        int sum = 0;
        for (int x : st) sum += x;
        return sum;
    }

    // APPROACH 2: Two stacks with operator precedence (shunting-yard style, evaluating immediately).
    // Time O(n)   Space O(n)
    static int twoStacks(String s) {
        Deque<Integer> nums = new ArrayDeque<>();
        Deque<Character> ops = new ArrayDeque<>();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ') continue;
            if (Character.isDigit(c)) {
                int v = 0;
                while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
                i--;
                nums.push(v);
            } else if (c == '(') ops.push(c);
            else if (c == ')') {
                while (ops.peek() != '(') applyTop(nums, ops);
                ops.pop();                                                           // discard '('
            } else {                                                                 // + - * /
                while (!ops.isEmpty() && ops.peek() != '(' && precedence(ops.peek()) >= precedence(c)) applyTop(nums, ops);
                ops.push(c);
            }
        }
        while (!ops.isEmpty()) applyTop(nums, ops);
        return nums.pop();
    }

    private static int precedence(char op) { return op == '+' || op == '-' ? 1 : 2; }

    private static void applyTop(Deque<Integer> nums, Deque<Character> ops) {
        char op = ops.pop();
        int b = nums.pop(), a = nums.pop();
        nums.push(op == '+' ? a + b : op == '-' ? a - b : op == '*' ? a * b : a / b);
    }

    // APPROACH 3 (OPTIMAL for clarity/extensibility): Recursive descent parser.
    // Time O(n)   Space O(depth)
    static int recursiveDescent(String s) { return new Parser(s).expr(); }

    private static class Parser {
        private final String s;
        private int i = 0;
        Parser(String s) { this.s = s; }

        private char peek() { while (i < s.length() && s.charAt(i) == ' ') i++; return i < s.length() ? s.charAt(i) : '\0'; }

        int expr() {
            int v = term();
            for (char c = peek(); c == '+' || c == '-'; c = peek()) { i++; int r = term(); v = c == '+' ? v + r : v - r; }
            return v;
        }

        int term() {
            int v = factor();
            for (char c = peek(); c == '*' || c == '/'; c = peek()) { i++; int r = factor(); v = c == '*' ? v * r : v / r; }
            return v;
        }

        int factor() {
            if (peek() == '(') { i++; int v = expr(); peek(); i++; return v; }          // consume ')'
            peek();
            int v = 0;
            while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
            return v;
        }
    }

    /*
     * TIPS & TRICKS
     *  - Learn the calculator ladder: RPN (150) -> + - ( ) (224) -> + - * / (227) -> everything (772).
     *    Each step adds exactly one idea: stack, parentheses recursion, precedence.
     *  - Precedence via grammar levels (expr / term / factor) is easy to extend and easy to get right.
     *  - Flush the pending operator at ')' and at the end of input. A forgotten flush is the #1 bug.
     *  - Related: 150, 224, 227, 394 Decode String, 726 Number of Atoms, 736 Parse Lisp, 3749 Evaluate Valid
     *    Expressions, 241 Different Ways to Add Parentheses.
     */

    public static void main(String[] args) {
        String[] in = {"1+1", "6-4/2", "2*(5+5*2)/3+(6/2+8)", "(2+6*3+5-(3*14/7+2)*5)+3", "42", " 3 + 5 / 2 ", "((2))", "2*3*4", "10-2-3", "100/10/5",
            "(1+(4+5+2)-3)+(6+8)", "0-5/2", "8/(3-1)*2", "2*(3+(4*(5+6)))"};
        int[] e = {2, 4, 21, -12, 42, 5, 2, 24, 5, 2, 23, -2, 8, 94};
        for (int i = 0; i < in.length; i++) {
            ck("recursiveStack", in[i], e[i], recursiveStack(in[i]));
            ck("twoStacks", in[i], e[i], twoStacks(in[i]));
            ck("recursiveDescent", in[i], e[i], recursiveDescent(in[i]));
        }
        Random rnd = new Random(77);                                                  // differential test on random expressions
        for (int it = 0; it < 5000; it++) {
            String expr = gen(rnd, 3);
            int a, b, c;
            try { a = recursiveStack(expr); b = twoStacks(expr); c = recursiveDescent(expr); }
            catch (ArithmeticException ex) { continue; }                              // division by zero in a random expression
            if (a != b || b != c) throw new AssertionError("mismatch on " + expr + " : " + a + " " + b + " " + c);
        }
        System.out.println("LC 772: all approaches passed");
    }

    private static String gen(Random r, int depth) {
        StringBuilder sb = new StringBuilder();
        int terms = 1 + r.nextInt(3);
        for (int i = 0; i < terms; i++) {
            if (i > 0) sb.append("+-*/".charAt(r.nextInt(4)));
            if (depth > 0 && r.nextInt(3) == 0) sb.append('(').append(gen(r, depth - 1)).append(')');
            else sb.append(1 + r.nextInt(20));
        }
        return sb.toString();
    }

    private static void ck(String n, String in, int e, int g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
