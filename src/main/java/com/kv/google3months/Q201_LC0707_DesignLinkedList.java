package com.kv.google3months;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * =====================================================================================
 * Q201 | LeetCode 707 - Design Linked List   [Medium]
 * Topics: Linked List, Design
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 707 - Design Linked List)
 *   https://leetcode.com/problems/design-linked-list/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Design your implementation of the linked list. You can choose to use a singly or doubly linked list.
 *
 *   A node in a singly linked list should have two attributes: val and next. val is the value of the current node, and
 *   next is a pointer/reference to the next node.
 *
 *   If you want to use the doubly linked list, you will need one more attribute prev to indicate the previous node in the
 *   linked list. Assume all nodes in the linked list are 0-indexed.
 *
 *   Implement the MyLinkedList class:
 *
 *   - MyLinkedList() Initializes the MyLinkedList object.
 *   - int get(int index) Get the value of the index^th node in the linked list. If the index is invalid, return -1.
 *   - void addAtHead(int val) Add a node of value val before the first element of the linked list. After the insertion,
 *     the new node will be the first node of the linked list.
 *
 *   - void addAtTail(int val) Append a node of value val as the last element of the linked list.
 *   - void addAtIndex(int index, int val) Add a node of value val before the index^th node in the linked list. If index
 *     equals the length of the linked list, the node will be appended to the end of the linked list. If index is greater
 *     than the length, the node will not be inserted.
 *
 *   - void deleteAtIndex(int index) Delete the index^th node in the linked list, if the index is valid.
 *
 *   Example 1:
 *
 *   Input
 *   ["MyLinkedList", "addAtHead", "addAtTail", "addAtIndex", "get", "deleteAtIndex", "get"]
 *   [[], [1], [3], [1, 2], [1], [1], [1]]
 *   Output
 *   [null, null, null, null, 2, null, 3]
 *
 *   Explanation
 *   MyLinkedList myLinkedList = new MyLinkedList();
 *   myLinkedList.addAtHead(1);
 *   myLinkedList.addAtTail(3);
 *   myLinkedList.addAtIndex(1, 2);    // linked list becomes 1->2->3
 *   myLinkedList.get(1);              // return 2
 *   myLinkedList.deleteAtIndex(1);    // now the linked list is 1->3
 *   myLinkedList.get(1);              // return 3
 *
 *   Constraints:
 *
 *   - 0 <= index, val <= 1000
 *   - Please do not use the built-in LinkedList library.
 *   - At most 2000 calls will be made to get, addAtHead, addAtTail, addAtIndex and deleteAtIndex.
 *
 * PROBLEM
 *   Implement MyLinkedList (0-indexed):
 *     get(index)                  value at index or -1 if invalid
 *     addAtHead(val) / addAtTail(val)
 *     addAtIndex(index, val)      insert BEFORE the node currently at `index`; index == size appends; index > size is ignored
 *     deleteAtIndex(index)        delete if the index is valid
 *
 * STEP 1: RECOGNISE THE PATTERN  -- the DUMMY (sentinel) node + a stored SIZE
 *   Almost every bug in linked-list code comes from special cases at the head/tail. Remove them with a SENTINEL:
 *     - singly linked: a dummy HEAD in front of node 0 -> "the node before index i" is always reachable
 *       (walk i steps from the dummy), so insert/delete are uniform
 *     - doubly linked: dummy HEAD and dummy TAIL; with a size you can walk from the NEARER end (halves the traversal)
 *   Keep `size` updated so bounds checks are O(1).
 *
 * STEP 2: EDGE CASES
 *   - index < 0 or index > size (insert) / index >= size (get, delete)
 *   - addAtIndex(size, v) == addAtTail ; addAtIndex(0, v) == addAtHead ; delete the head / the tail / the only node
 *   - operations on an empty list ; many mixed operations (differential testing against ArrayList finds mistakes fast)
 */
public class Q201_LC0707_DesignLinkedList {

    interface IList { int get(int i); void addAtHead(int v); void addAtTail(int v); void addAtIndex(int i, int v); void deleteAtIndex(int i); }

    // APPROACH 1: Backed by an ArrayList (reference behaviour; O(n) shifts on insert/delete).
    static class ArrayBacked implements IList {

        private final List<Integer> list = new ArrayList<>();

        public int get(int i) { 
            return i < 0 || i >= list.size() ? -1 : list.get(i); 
        }

        public void addAtHead(int v) { list.add(0, v); }
        public void addAtTail(int v) { list.add(v); }
        public void addAtIndex(int i, int v) { if (i >= 0 && i <= list.size()) list.add(i, v); }
        public void deleteAtIndex(int i) { if (i >= 0 && i < list.size()) list.remove(i); }
    }

    // APPROACH 2: Singly linked list with a dummy head and a size counter.
    // get/addAtIndex/deleteAtIndex O(index)   addAtHead O(1)   addAtTail O(size)
    static class SinglyLinked implements IList {

        private static class Node { 
            int val; 
            Node next; 
            Node(int v) { val = v; } 
        }

        private final Node dummy = new Node(0);
        private int size = 0;

        private Node before(int index) { 
            Node cur = dummy; 
            for (int i = 0; i < index; i++) 
                cur = cur.next; 
            return cur; 
        }   // node preceding `index`

        public int get(int i) { return i < 0 || i >= size ? -1 : before(i).next.val; }
        public void addAtHead(int v) { addAtIndex(0, v); }
        public void addAtTail(int v) { addAtIndex(size, v); }

        public void addAtIndex(int i, int v) {
            if (i < 0 || i > size) return;
            Node prev = before(i), n = new Node(v);
            n.next = prev.next;
            prev.next = n;
            size++;
        }
        
        public void deleteAtIndex(int i) {
            if (i < 0 || i >= size) return;
            Node prev = before(i);
            prev.next = prev.next.next;
            size--;
        }
    }

    // APPROACH 3 (OPTIMAL ergonomics): Doubly linked list with dummy head AND tail; traverse from the closer end.
    // addAtHead/addAtTail O(1)   get/addAtIndex/deleteAtIndex O(min(index, size - index))
    static class DoublyLinked implements IList {
        private static class Node { int val; Node prev, next; Node(int v) { val = v; } }
        private final Node head = new Node(0), tail = new Node(0);
        private int size = 0;

        DoublyLinked() { head.next = tail; tail.prev = head; }

        private Node nodeAt(int index) {                                    // 0 <= index <= size (size = the tail sentinel)
            Node cur;
            if (index < size - index) { cur = head.next; for (int i = 0; i < index; i++) cur = cur.next; }
            else { cur = tail; for (int i = size; i > index; i--) cur = cur.prev; }
            return cur;
        }

        public int get(int i) { return i < 0 || i >= size ? -1 : nodeAt(i).val; }
        public void addAtHead(int v) { insertBefore(head.next, v); }
        public void addAtTail(int v) { insertBefore(tail, v); }
        public void addAtIndex(int i, int v) { if (i >= 0 && i <= size) insertBefore(nodeAt(i), v); }
        public void deleteAtIndex(int i) {
            if (i < 0 || i >= size) return;
            Node n = nodeAt(i);
            n.prev.next = n.next;
            n.next.prev = n.prev;
            size--;
        }

        private void insertBefore(Node target, int v) {
            Node n = new Node(v);
            n.prev = target.prev;
            n.next = target;
            target.prev.next = n;
            target.prev = n;
            size++;
        }
    }

    /*
     * TIPS & TRICKS
     *  - Sentinel nodes eliminate head/tail special cases; "the node BEFORE index i" is the universal handle for insert
     *    and delete in a singly linked list.
     *  - Doubly linked + size: walk from the nearer end; two sentinels make insertBefore/remove branch-free.
     *  - Test a data-structure design by DIFFERENTIAL TESTING against a trivially-correct implementation (ArrayList) on
     *    thousands of random operations - the fastest way to find off-by-one errors.
     *  - Related: Q076 146 LRU Cache (doubly linked list + map), 622 Design Circular Queue, 641 Deque, 705/706 Design
     *    HashSet/HashMap, 432 All O(1), 1472 Browser History, Q125 460.
     */

    public static void main(String[] args) {
        IList l = new SinglyLinked();                                      // the LeetCode example
        l.addAtHead(1); l.addAtTail(3); l.addAtIndex(1, 2);
        ck(2, l.get(1)); l.deleteAtIndex(1); ck(3, l.get(1));

        Random rnd = new Random(5);
        for (int round = 0; round < 200; round++) {
            IList a = new ArrayBacked(), b = new SinglyLinked(), c = new DoublyLinked();
            for (int step = 0; step < 400; step++) {
                int op = rnd.nextInt(5), idx = rnd.nextInt(12) - 1, v = rnd.nextInt(100);
                switch (op) {
                    case 0: a.addAtHead(v); b.addAtHead(v); c.addAtHead(v); break;
                    case 1: a.addAtTail(v); b.addAtTail(v); c.addAtTail(v); break;
                    case 2: a.addAtIndex(idx, v); b.addAtIndex(idx, v); c.addAtIndex(idx, v); break;
                    case 3: a.deleteAtIndex(idx); b.deleteAtIndex(idx); c.deleteAtIndex(idx); break;
                    default: { int e = a.get(idx); ck(e, b.get(idx)); ck(e, c.get(idx)); }
                }
            }
            for (int i = -1; i < 40; i++) { int e = a.get(i); ck(e, b.get(i)); ck(e, c.get(i)); }
        }
        System.out.println("LC 707: all approaches passed");
    }

    private static void ck(int e, int g) { if (e != g) throw new AssertionError("expected " + e + " got " + g); }
}
