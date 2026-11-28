"""LC 297 · Serialize and Deserialize Binary Tree (Hard)  [NEW]
                                                  Java: trees/LC0297_SerializeDeserializeBinaryTree.java

Pattern : preorder with a null marker; preorder + nulls determines the tree uniquely, so
          deserialisation is one recursive pass consuming an iterator.
Optimal : O(n) both ways.
Discussion points: delimiter/escaping/versioning, binary encoding, recursion depth on a
degenerate tree (use BFS format), BST-only (LC 449) needs no null markers.
"""
from __future__ import annotations

from typing import Iterator, Optional

from lcoptimized.common.check import eq, is_true
from lcoptimized.common.nodes import TreeNode, to_level_order

NULL = "#"


def serialize(root: Optional[TreeNode]) -> str:
    out: list[str] = []

    def write(node: Optional[TreeNode]) -> None:
        if node is None:
            out.append(NULL)
            return
        out.append(str(node.val))
        write(node.left)
        write(node.right)
    write(root)
    return ",".join(out)


def deserialize(data: str) -> Optional[TreeNode]:
    tokens: Iterator[str] = iter(data.split(","))

    def read() -> Optional[TreeNode]:
        t = next(tokens)
        if t == NULL:
            return None
        node = TreeNode(int(t))
        node.left = read()
        node.right = read()
        return node
    return read()


def main() -> None:
    t = TreeNode.of(1, 2, 3, None, None, 4, 5, -6)
    s = serialize(t)
    eq(s, "1,2,#,#,3,4,-6,#,#,#,5,#,#")
    eq(to_level_order(deserialize(s)), to_level_order(t))
    is_true(deserialize(serialize(None)) is None)


if __name__ == "__main__":
    main()
