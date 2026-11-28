package com.kv.google3months;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * =====================================================================================
 * Q120 | LeetCode 224 - Basic Calculator   [Hard]
 * Topics: Math, String, Stack, Recursion
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 224 - Basic Calculator)
 *   https://leetcode.com/problems/basic-calculator/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Given a string s representing a valid expression, implement a basic calculator to evaluate it, and return the result
 *   of the evaluation.
 *
 *   Note: You are not allowed to use any built-in function which evaluates strings as mathematical expressions, such as
 *   eval().
 *
 *   Example 1:
 *
 *   Input: s = "1 + 1"
 *   Output: 2
 *
 *   Example 2:
 *
 *   Input: s = " 2-1 + 2 "
 *   Output: 3
 *
 *   Example 3:
 *
 *   Input: s = "(1+(4+5+2)-3)+(6+8)"
 *   Output: 23
 *
 *   Constraints:
 *
 *   - 1 <= s.length <= 3 * 10^5
 *   - s consists of digits, '+', '-', '(', ')', and ' '.
 *   - s represents a valid expression.
 *   - '+' is not used as a unary operation (i.e., "+1" and "+(2 + 3)" is invalid).
 *   - '-' could be used as a unary operation (i.e., "-1" and "-(2 + 3)" is valid).
 *   - There will be no two consecutive operators in the input.
 *   - Every number and running calculation will fit in a signed 32-bit integer.
 *
 * PROBLEM
 *   Evaluate an expression with non-negative integers, '+', '-', parentheses and spaces. Unary minus is
 *   allowed in front of a number or parenthesis ("-(2+3)", "1-(-2)"). No * or / (that is Q105 / LC 772).
 *   " 2-1 + 2 " -> 3      "(1+(4+5+2)-3)+(6+8)" -> 23
 *
 * STEP 1: RECOGNISE THE PATTERN  -- SIGN-PROPAGATION
 *   Without * and /, parentheses only decide the SIGN each number ends up with:
 *   a '-' before '(' flips the sign of EVERYTHING inside. Keep the net sign of the current context on a
 *   STACK: entering '(' pushes (currentSign * signBeforeParen); ')' pops it. Then every number is added as
 *   `sign * value` into ONE running sum - no operand stack, no recursion.
 *   Alternatives: a stack of (sum-so-far, sign) frames, or recursion per parenthesis, or turning unary minus
 *   into "0 - x" and using two stacks.
 *
 * STEP 2: EDGE CASES
 *   - spaces everywhere ; multi-digit numbers ; nested parentheses ; "(1)" ; a single number
 *   - unary minus at the start ("-1+2") or right after '(' ("(-3)") - the "0" trick or the sign stack both handle it
 *   - result can be negative ; Integer overflow does not occur under the constraints
 */
public class Q120_LC0224_BasicCalculator {

    // APPROACH 1 (OPTIMAL, elegant): One running result + a stack of context signs.
    // Time O(n)   Space O(depth)
    static int signStack(String s) {
        Deque<Integer> signs = new ArrayDeque<>();
        signs.push(1);                                         // sign of the outermost context
        int sign = 1, result = 0;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == ' ') continue;
            if (Character.isDigit(c)) {
                int v = 0;
                while (i < s.length() && Character.isDigit(s.charAt(i))) v = v * 10 + (s.charAt(i++) - '0');
                i--;
                result += sign * v;
            } else if (c == '+') sign = signs.peek();
            else if (c == '-') sign = -signs.peek();
            else if (c == '(') { signs.push(sign); sign = signs.peek(); }   // inside, a leading '+' keeps the context sign
            else if (c == ')') signs.pop();
        }
        return result;
    }

    // APPROACH 2: Stack of frames (result so far, sign of the parenthesis) - the classic LeetCode answer.
    // Time O(n)   Space O(depth)
    static int frameStack(String s) {
        Deque<Integer> st = new ArrayDeque<>();
        int result = 0, sign = 1, num = 0;
        for (char c : s.toCharArray()) {
            if (Character.isDigit(c)) num = num * 10 + (c - '0');
            else if (c == '+' || c == '-') { result += sign * num; num = 0; sign = c == '+' ? 1 : -1; }
            else if (c == '(') { st.push(result); st.push(sign); result = 0; sign = 1; }   // save the outer state
            else if (c == ')') { result += sign * num; num = 0; result *= st.pop(); result += st.pop(); }
        }
        return result + sign * num;
    }

    // APPROACH 3: Recursion - each '(' evaluates its group and returns one number.
    // Time O(n)   Space O(depth)
    static int recursive(String s) { return eval(s, new int[] {0}); }

    private static int eval(String s, int[] pos) {
        int result = 0, sign = 1, num = 0;
        while (pos[0] < s.length()) {
            char c = s.charAt(pos[0]++);
            if (Character.isDigit(c)) num = num * 10 + (c - '0');
            else if (c == '+' || c == '-') { result += sign * num; num = 0; sign = c == '+' ? 1 : -1; }
            else if (c == '(') num = eval(s, pos);
            else if (c == ')') break;
        }
        return result + sign * num;
    }

    /*
     * TIPS & TRICKS
     *  - No multiplication => parentheses only change signs. Track the sign, add numbers directly.
     *  - Two classic implementations: sign stack (shortest) and frame stack (save result+sign at '(').
     *  - Flush the pending number at '+', '-', ')' and at the END of the string.
     *  - Unary minus: initial sign handling covers "-1" and "(-3)" automatically in these versions.
     *  - The calculator ladder: 150 RPN -> 224 -> 227 (precedence) -> 772 (both) -> 726 Number of Atoms.
     */

    public static void main(String[] args) {
        String[] in = {"1 + 1", " 2-1 + 2 ", "(1+(4+5+2)-3)+(6+8)", "-(2+3)", "1-(-2)", "(1)", "42", "- (3 + (4 + 5))", "10-(2+3)-(4-(1-2))", "((7))-(((3)))", "-1+2", "2147483647"};
        int[] e = {2, 3, 23, -5, 3, 1, 42, -12, 0, 4, 1, 2147483647};
        for (int i = 0; i < in.length; i++) {
            ck("signStack", in[i], e[i], signStack(in[i]));
            ck("frameStack", in[i], e[i], frameStack(in[i]));
            ck("recursive", in[i], e[i], recursive(in[i]));
        }
        System.out.println("LC 224: all approaches passed");
    }

    private static void ck(String n, String in, int e, int g) { if (e != g) throw new AssertionError(n + "(\"" + in + "\") expected " + e + " got " + g); }
}
