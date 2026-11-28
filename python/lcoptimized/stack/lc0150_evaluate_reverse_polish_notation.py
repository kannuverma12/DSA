"""LC 150 · Evaluate Reverse Polish Notation (Medium)   Java: stack/LC0150_EvaluateReversePolishNotation.java

Pattern : operand stack; an operator pops b then a and pushes a op b.
Optimal : O(n) time and space.
Python  : division must truncate toward zero. `a // b` floors (-7 // 2 == -4), so use
          int(a / b) - fine for 32-bit operands (exact in a double) - or a sign-aware //.
Follow-up: infix with precedence (Basic Calculator LC 224/227) -> shunting-yard or recursive descent.
"""
from __future__ import annotations

import operator

from lcoptimized.common.check import eq

OPS = {"+": operator.add, "-": operator.sub, "*": operator.mul, "/": lambda a, b: int(a / b)}


def eval_rpn(tokens: list[str]) -> int:
    stack: list[int] = []
    for t in tokens:
        if t in OPS:
            b = stack.pop()
            a = stack.pop()
            stack.append(OPS[t](a, b))
        else:
            stack.append(int(t))
    return stack[0]


def main() -> None:
    eq(eval_rpn(["2", "1", "+", "3", "*"]), 9)
    eq(eval_rpn(["4", "13", "5", "/", "+"]), 6)
    eq(eval_rpn(["10", "6", "9", "3", "+", "-11", "*", "/", "*", "17", "+", "5", "+"]), 22)
    eq(eval_rpn(["-7", "2", "/"]), -3)


if __name__ == "__main__":
    main()
