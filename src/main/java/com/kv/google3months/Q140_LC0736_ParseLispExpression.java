package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * =====================================================================================
 * Q140 | LeetCode 736 - Parse Lisp Expression   [Hard]
 * Topics: Hash Table, String, Stack, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 736 - Parse Lisp Expression)
 *   https://leetcode.com/problems/parse-lisp-expression/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   You are given a string expression representing a Lisp-like expression to return the integer value of.
 *
 *   The syntax for these expressions is given as follows.
 *
 *   - An expression is either an integer, let expression, add expression, mult expression, or an assigned variable.
 *     Expressions always evaluate to a single integer.
 *
 *   - (An integer could be positive or negative.)
 *   - A let expression takes the form "(let v_1 e_1 v_2 e_2 ... v_n e_n expr)", where let is always the string "let", then
 *     there are one or more pairs of alternating variables and expressions, meaning that the first variable v_1 is
 *     assigned the value of the expression e_1, the second variable v_2 is assigned the value of the expression e_2, and
 *     so on sequentially; and then the value of this let expression is the value of the expression expr.
 *
 *   - An add expression takes the form "(add e_1 e_2)" where add is always the string "add", there are always two
 *     expressions e_1, e_2 and the result is the addition of the evaluation of e_1 and the evaluation of e_2.
 *
 *   - A mult expression takes the form "(mult e_1 e_2)" where mult is always the string "mult", there are always two
 *     expressions e_1, e_2 and the result is the multiplication of the evaluation of e1 and the evaluation of e2.
 *
 *   - For this question, we will use a smaller subset of variable names. A variable starts with a lowercase letter, then
 *     zero or more lowercase letters or digits. Additionally, for your convenience, the names "add", "let", and "mult" are
 *     protected and will never be used as variable names.
 *
 *   - Finally, there is the concept of scope. When an expression of a variable name is evaluated, within the context of
 *     that evaluation, the innermost scope (in terms of parentheses) is checked first for the value of that variable, and
 *     then outer scopes are checked sequentially. It is guaranteed that every expression is legal. Please see the examples
 *     for more details on the scope.
 *
 *   Example 1:
 *
 *   Input: expression = "(let x 2 (mult x (let x 3 y 4 (add x y))))"
 *   Output: 14
 *   Explanation: In the expression (add x y), when checking for the value of the variable x,
 *   we check from the innermost scope to the outermost in the context of the variable we are trying to evaluate.
 *   Since x = 3 is found first, the value of x is 3.
 *
 *   Example 2:
 *
 *   Input: expression = "(let x 3 x 2 x)"
 *   Output: 2
 *   Explanation: Assignment in let statements is processed sequentially.
 *
 *   Example 3:
 *
 *   Input: expression = "(let x 1 y 2 x (add x y) (add x y))"
 *   Output: 5
 *   Explanation: The first (add x y) evaluates as 3, and is assigned to x.
 *   The second (add x y) evaluates as 3+2 = 5.
 *
 *   Constraints:
 *
 *   - 1 <= expression.length <= 2000
 *   - There are no leading or trailing spaces in expression.
 *   - All tokens are separated by a single space in expression.
 *   - The answer and all intermediate calculations of that answer are guaranteed to fit in a 32-bit integer.
 *   - The expression is guaranteed to be legal and evaluate to an integer.
 *
 * PROBLEM
 *   Evaluate a Lisp-like expression. An expression is an integer, a variable, or one of:
 *     (let v1 e1 v2 e2 ... vn en expr)  : assign vi = ei in order, then evaluate `expr` with those bindings
 *     (add e1 e2)  : e1 + e2          (mult e1 e2) : e1 * e2
 *   Variables are lowercase-start names; INNER scopes shadow outer ones; the value of let is the value of expr.
 *   "(let x 2 (mult x (let x 3 y 4 (add x y))))" -> 14      "(let x 3 x 2 x)" -> 2
 *
 * STEP 1: RECOGNISE THE PATTERN  -- recursive evaluator + SCOPE CHAIN
 *   A tiny interpreter. Tokenise ( ) and atoms, then evaluate recursively:
 *       atom -> number or variable lookup in the SCOPE STACK (innermost first)
 *       (add/mult a b) -> evaluate both operands
 *       (let ...)     -> push a new scope; loop { if the token is a variable AND the next token is not ')' it is
 *                        an ASSIGNMENT (name, then evaluate its expression); otherwise it is the FINAL
 *                        expression: evaluate it }; pop the scope.
 *   Scopes: a Deque<Map<String,Integer>> searched from the top; popping restores the outer meaning (shadowing).
 *
 * STEP 2: EDGE CASES
 *   - negative numbers ("-2") are atoms, not operators ; names with digits ("a1", "b2")
 *   - a variable assigned from another variable ("(let x 1 y x y)") ; reassignment inside the same let
 *   - nested let that shadows then restores ; let whose final expression is a bare variable
 *   - ambiguity: "x" followed by ')' is the FINAL expression, "x" followed by anything else is an assignment
 */
public class Q140_LC0736_ParseLispExpression {

    // ---------- tokenizer shared by the first approach ----------
    private static List<String> tokenize(String s) {
        List<String> tokens = new ArrayList<>();
        for (int i = 0; i < s.length(); ) {
            char c = s.charAt(i);
            if (c == '(' || c == ')') { tokens.add(String.valueOf(c)); i++; }
            else if (c == ' ') i++;
            else { int j = i; while (j < s.length() && s.charAt(j) != ' ' && s.charAt(j) != ')' && s.charAt(j) != '(') j++; tokens.add(s.substring(i, j)); i = j; }
        }
        return tokens;
    }

    // APPROACH 1: Token stream + recursive descent with a stack of scopes.
    // Time O(n * depth) worst (variable lookup walks the scope chain)   Space O(n)
    static int tokenInterpreter(String expression) {
        return new Interp(tokenize(expression)).eval();
    }

    private static class Interp {
        private final List<String> t;
        private int p = 0;
        private final Deque<Map<String, Integer>> scopes = new ArrayDeque<>();

        Interp(List<String> tokens) { t = tokens; }

        int eval() {
            String tok = t.get(p++);
            if (!tok.equals("(")) return atom(tok);
            String op = t.get(p++);
            int result;
            if (op.equals("add") || op.equals("mult")) {
                int a = eval(), b = eval();
                result = op.equals("add") ? a + b : a * b;
            } else {                                                        // let
                scopes.push(new HashMap<>());
                while (true) {
                    String cur = t.get(p);
                    boolean isName = !cur.equals("(") && !cur.equals(")") && !isNumber(cur);
                    if (isName && !t.get(p + 1).equals(")")) {              // assignment: name expr
                        p++;
                        scopes.peek().put(cur, eval());
                    } else { result = eval(); break; }                      // final expression
                }
                scopes.pop();
            }
            p++;                                                            // consume ')'
            return result;
        }

        private int atom(String tok) {
            if (isNumber(tok)) return Integer.parseInt(tok);
            for (Map<String, Integer> scope : scopes) if (scope.containsKey(tok)) return scope.get(tok);   // deque iterates from the top
            throw new IllegalStateException("undefined variable " + tok);
        }
    }

    private static boolean isNumber(String s) { return Character.isDigit(s.charAt(0)) || (s.charAt(0) == '-' && s.length() > 1); }

    // APPROACH 2: String-splitting recursion; each recursive call receives a COPY of the current scope.
    // Simpler to write, copies maps (O(n * vars)).
    static int splitRecursion(String expression) { return eval(expression, new HashMap<>()); }

    private static int eval(String e, Map<String, Integer> scope) {
        if (e.charAt(0) != '(') return isNumber(e) ? Integer.parseInt(e) : scope.get(e);
        List<String> parts = split(e.substring(1, e.length() - 1));       // strip the outer parentheses and split at depth 0
        String op = parts.get(0);
        if (op.equals("add")) return eval(parts.get(1), scope) + eval(parts.get(2), scope);
        if (op.equals("mult")) return eval(parts.get(1), scope) * eval(parts.get(2), scope);
        Map<String, Integer> inner = new HashMap<>(scope);                 // let: shadowing via a copy
        for (int i = 1; i + 1 < parts.size(); i += 2) inner.put(parts.get(i), eval(parts.get(i + 1), inner));
        return eval(parts.get(parts.size() - 1), inner);
    }

    private static List<String> split(String s) {
        List<String> parts = new ArrayList<>();
        int depth = 0, start = 0;
        for (int i = 0; i <= s.length(); i++) {
            if (i == s.length() || (s.charAt(i) == ' ' && depth == 0)) {
                if (i > start) parts.add(s.substring(start, i));
                start = i + 1;
            } else if (s.charAt(i) == '(') depth++;
            else if (s.charAt(i) == ')') depth--;
        }
        return parts;
    }

    /*
     * TIPS & TRICKS
     *  - "Evaluate an expression language with variables" => tokenise, recurse, keep a SCOPE STACK (or copy the
     *    map per scope). Shadowing falls out of searching the innermost scope first and popping on exit.
     *  - Telling `x` (final expression) from `x <expr>` (assignment) = look at the NEXT token: ')' => final.
     *  - Splitting a parenthesised expression at depth-0 spaces gives its children; recurse on each.
     *  - Related: 224/772 Basic Calculator (infix), 150 RPN, 394 Decode String, 726 Number of Atoms,
     *    3749 Evaluate Valid Expressions, 1096 Brace Expansion II, 439 Ternary Expression Parser.
     */

    public static void main(String[] args) {
        String[] in = {"(add 1 2)", "(mult 3 (add 2 3))", "(let x 2 (mult x 5))", "(let x 2 (mult x (let x 3 y 4 (add x y))))", "(let x 3 x 2 x)", "(let x 1 y 2 x (add x y) (add x y))",
            "(let x 2 (add (let x 3 (let x 4 x)) x))", "(let a1 3 b2 (add a1 1) b2)", "(let x -2 y x y)", "42", "(let x 7 -12)", "(add 1 (mult 2 (add 3 (mult 4 5))))", "(let x 1 (let x 2 x) )"};
        int[] e = {3, 15, 10, 14, 2, 5, 6, 4, -2, 42, -12, 47, 2};
        for (int i = 0; i < in.length; i++) {
            ck("tokenInterpreter", in[i], e[i], tokenInterpreter(in[i].trim()));
            ck("splitRecursion", in[i], e[i], splitRecursion(in[i].trim().replace(" )", ")")));
        }
        System.out.println("LC 736: all approaches passed");
    }

    private static void ck(String n, String in, int e, int g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
