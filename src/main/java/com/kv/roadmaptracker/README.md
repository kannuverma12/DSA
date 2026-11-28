# roadmaptracker - the 12-day sprint, in tracker order

Same order as section 9 "Roadmap tracker" of `google3months/DSA_Training_Playbook.html`. Each day has its own
subfolder (`d01_arr_hashmap/`, `d02_slidingwindow_binsearch/`, …), which is also its Java package.
Files are named `<C|S><slot>_LC<id>_<Title>`, e.g. `d01_arr_hashmap/C01_LC0001_TwoSum.java`
(`C` = Core, `S` = Stretch), so inside a folder they sort in study order.
Each file's first line `// ROADMAP: Day N · <topic> · Core k of n` (or `Stretch k of n`) gives its exact slot.
**Core** = do it in the sprint, **Stretch** = only if ahead.

| Folder | Day | Topic |
|---|---|---|
| `d01_arr_hashmap/` | D01 | Arrays, hashing, prefix sums, two pointers |
| `d02_slidingwindow_binsearch/` | D02 | Sliding window, binary search |
| `d03_binarysearch_stack/` | D03 | Binary search on the answer, stacks |
| `d04_heap_intervals/` | D04 | Heap, intervals, linked-list basics |
| `d05_linkedlist_tree/` | D05 | Linked list, tree basics |
| `d06_tree_bst_trie/` | D06 | Trees, BST, trie |
| `d07_graph_bfs_dfs/` | D07 | Graphs: BFS / DFS, topological sort |
| `d08_unionfind_dijkstra/` | D08 | Union-find, Dijkstra, backtracking intro |
| `d09_backtracking_dp/` | D09 | Backtracking, DP introduction |
| `d10_dp_1d_grid/` | D10 | DP: 1-D, grid, knapsack |
| `d11_dp_strings_design/` | D11 | DP on strings, LIS, design |
| `d12_greedy_bits_math/` | D12 | Greedy, bits, math, matrix |

These are copies; `google3months/` and `topicwisequestions/` are unchanged. The 15 *external* problems
(missing from the Google list) are new editorials written for this folder, with paraphrased statements.

Compile and run one file:

    javac --release 8 -d /tmp/out src/main/java/com/kv/roadmaptracker/*/*.java
    java -ea -cp /tmp/out com.kv.roadmaptracker.<folder>.<ClassName>
    # e.g. com.kv.roadmaptracker.d01_arr_hashmap.C01_LC0001_TwoSum


## Day 1 · Arrays, hashing, prefix sums, two pointers

_Trade memory for speed; prefix sums; move the pointer that cannot improve._  
Core 10 · Stretch 2

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Easy | 1 | [Two Sum](d01_arr_hashmap/C01_LC0001_TwoSum.java) | external (new) |
| C2 | Medium | 49 | [Group Anagrams](d01_arr_hashmap/C02_LC0049_GroupAnagrams.java) | topicwisequestions/T01_HashMap_01_LC0049_GroupAnagrams |
| C3 | Medium | 128 | [Longest Consecutive Sequence](d01_arr_hashmap/C03_LC0128_LongestConsecutiveSequence.java) | topicwisequestions/T01_HashMap_02_LC0128_LongestConsecutiveSequence |
| C4 | Medium | 238 | [Product Of Array Except Self](d01_arr_hashmap/C04_LC0238_ProductOfArrayExceptSelf.java) | topicwisequestions/T28_ArrayTricks_08_LC0238_ProductOfArrayExceptSelf |
| C5 | Medium | 560 | [Subarray Sum Equals K](d01_arr_hashmap/C05_LC0560_SubarraySumEqualsK.java) | topicwisequestions/T03_PrefixSum_03_LC0560_SubarraySumEqualsK |
| C6 | Medium | 525 | [Contiguous Array](d01_arr_hashmap/C06_LC0525_ContiguousArray.java) | topicwisequestions/T03_PrefixSum_01_LC0525_ContiguousArray |
| C7 | Medium | 167 | [Two Sum II Input Array Is Sorted](d01_arr_hashmap/C07_LC0167_TwoSumIIInputArrayIsSorted.java) | topicwisequestions/T04_TwoPointers_05_LC0167_TwoSumIIInputArrayIsSorted |
| C8 | Medium | 15 | [Three Sum](d01_arr_hashmap/C08_LC0015_ThreeSum.java) | topicwisequestions/T04_TwoPointers_01_LC0015_ThreeSum |
| C9 | Medium | 11 | [Container With Most Water](d01_arr_hashmap/C09_LC0011_ContainerWithMostWater.java) | topicwisequestions/T04_TwoPointers_02_LC0011_ContainerWithMostWater |
| C10 | Hard | 42 | [Trapping Rain Water](d01_arr_hashmap/C10_LC0042_TrappingRainWater.java) | topicwisequestions/T04_TwoPointers_09_LC0042_TrappingRainWater |
| S1 | Medium | 974 | [Subarray Sums Divisible By K](d01_arr_hashmap/S01_LC0974_SubarraySumsDivisibleByK.java) | topicwisequestions/T03_PrefixSum_06_LC0974_SubarraySumsDivisibleByK |
| S2 | Hard | 41 | [First Missing Positive](d01_arr_hashmap/S02_LC0041_FirstMissingPositive.java) | topicwisequestions/T28_ArrayTricks_11_LC0041_FirstMissingPositive |

## Day 2 · Sliding window, binary search

_Grow right, shrink left; one lower-bound template._  
Core 9 · Stretch 1

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Easy | 704 | [Binary Search](d02_slidingwindow_binsearch/C01_LC0704_BinarySearch.java) | external (new) |
| C2 | Medium | 3 | [Longest Substring Without Repeating](d02_slidingwindow_binsearch/C02_LC0003_LongestSubstringWithoutRepeating.java) | topicwisequestions/T02_SlidingWindow_01_LC0003_LongestSubstringWithoutRepeating |
| C3 | Medium | 424 | [Longest Repeating Character Replacement](d02_slidingwindow_binsearch/C03_LC0424_LongestRepeatingCharacterReplacement.java) | topicwisequestions/T02_SlidingWindow_02_LC0424_LongestRepeatingCharacterReplacement |
| C4 | Medium | 209 | [Minimum Size Subarray Sum](d02_slidingwindow_binsearch/C04_LC0209_MinimumSizeSubarraySum.java) | topicwisequestions/T02_SlidingWindow_07_LC0209_MinimumSizeSubarraySum |
| C5 | Medium | 34 | [Find First And Last Position In Sorted Array](d02_slidingwindow_binsearch/C05_LC0034_FindFirstAndLastPositionInSortedArray.java) | topicwisequestions/T05_BinarySearch_01_LC0034_FindFirstAndLastPositionInSortedArray |
| C6 | Medium | 33 | [Search In Rotated Sorted Array](d02_slidingwindow_binsearch/C06_LC0033_SearchInRotatedSortedArray.java) | topicwisequestions/T05_BinarySearch_03_LC0033_SearchInRotatedSortedArray |
| C7 | Medium | 153 | [Find Minimum In Rotated Sorted Array](d02_slidingwindow_binsearch/C07_LC0153_FindMinimumInRotatedSortedArray.java) | topicwisequestions/T05_BinarySearch_04_LC0153_FindMinimumInRotatedSortedArray |
| C8 | Medium | 162 | [Find Peak Element](d02_slidingwindow_binsearch/C08_LC0162_FindPeakElement.java) | topicwisequestions/T05_BinarySearch_02_LC0162_FindPeakElement |
| C9 | Hard | 76 | [Minimum Window Substring](d02_slidingwindow_binsearch/C09_LC0076_MinimumWindowSubstring.java) | topicwisequestions/T02_SlidingWindow_14_LC0076_MinimumWindowSubstring |
| S1 | Hard | 4 | [Median Of Two Sorted Arrays](d02_slidingwindow_binsearch/S01_LC0004_MedianOfTwoSortedArrays.java) | topicwisequestions/T05_BinarySearch_06_LC0004_MedianOfTwoSortedArrays |

## Day 3 · Binary search on the answer, stacks

_Monotone yes/no check; nearest greater/smaller with a monotonic stack._  
Core 8 · Stretch 3

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Easy | 20 | [Valid Parentheses](d03_binarysearch_stack/C01_LC0020_ValidParentheses.java) | external (new) |
| C2 | Medium | 875 | [Koko Eating Bananas](d03_binarysearch_stack/C02_LC0875_KokoEatingBananas.java) | topicwisequestions/T06_BinarySearchOnAnswer_01_LC0875_KokoEatingBananas |
| C3 | Medium | 1011 | [Capacity To Ship Packages Within D Days](d03_binarysearch_stack/C03_LC1011_CapacityToShipPackagesWithinDDays.java) | topicwisequestions/T06_BinarySearchOnAnswer_05_LC1011_CapacityToShipPackagesWithinDDays |
| C4 | Medium | 150 | [Evaluate Reverse Polish Notation](d03_binarysearch_stack/C04_LC0150_EvaluateReversePolishNotation.java) | topicwisequestions/T08_StackParsing_01_LC0150_EvaluateReversePolishNotation |
| C5 | Medium | 739 | [Daily Temperatures](d03_binarysearch_stack/C05_LC0739_DailyTemperatures.java) | topicwisequestions/T07_MonotonicStack_01_LC0739_DailyTemperatures |
| C6 | Hard | 410 | [Split Array Largest Sum](d03_binarysearch_stack/C06_LC0410_SplitArrayLargestSum.java) | topicwisequestions/T06_BinarySearchOnAnswer_06_LC0410_SplitArrayLargestSum |
| C7 | Hard | 239 | [Sliding Window Maximum](d03_binarysearch_stack/C07_LC0239_SlidingWindowMaximum.java) | topicwisequestions/T07_MonotonicStack_05_LC0239_SlidingWindowMaximum |
| C8 | Hard | 84 | [Largest Rectangle In Histogram](d03_binarysearch_stack/C08_LC0084_LargestRectangleInHistogram.java) | topicwisequestions/T07_MonotonicStack_06_LC0084_LargestRectangleInHistogram |
| S1 | Medium | 394 | [Decode String](d03_binarysearch_stack/S01_LC0394_DecodeString.java) | topicwisequestions/T08_StackParsing_05_LC0394_DecodeString |
| S2 | Medium | 402 | [Remove K Digits](d03_binarysearch_stack/S02_LC0402_RemoveKDigits.java) | topicwisequestions/T07_MonotonicStack_02_LC0402_RemoveKDigits |
| S3 | Medium | 901 | [Online Stock Span](d03_binarysearch_stack/S03_LC0901_OnlineStockSpan.java) | topicwisequestions/T07_MonotonicStack_04_LC0901_OnlineStockSpan |

## Day 4 · Heap, intervals, linked-list basics

_Keep the current best cheaply; sort intervals and sweep._  
Core 9 · Stretch 4

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Easy | 206 | [Reverse Linked List](d04_heap_intervals/C01_LC0206_ReverseLinkedList.java) | external (new) |
| C2 | Easy | 21 | [Merge Two Sorted Lists](d04_heap_intervals/C02_LC0021_MergeTwoSortedLists.java) | external (new) |
| C3 | Medium | 347 | [Top K Frequent Elements](d04_heap_intervals/C03_LC0347_TopKFrequentElements.java) | topicwisequestions/T09_Heap_01_LC0347_TopKFrequentElements |
| C4 | Medium | 215 | [Kth Largest Element In An Array](d04_heap_intervals/C04_LC0215_KthLargestElementInAnArray.java) | topicwisequestions/T09_Heap_02_LC0215_KthLargestElementInAnArray |
| C5 | Medium | 56 | [Merge Intervals](d04_heap_intervals/C05_LC0056_MergeIntervals.java) | topicwisequestions/T10_Intervals_01_LC0056_MergeIntervals |
| C6 | Medium | 57 | [Insert Interval](d04_heap_intervals/C06_LC0057_InsertInterval.java) | topicwisequestions/T10_Intervals_05_LC0057_InsertInterval |
| C7 | Medium | 253 | [Meeting Rooms II](d04_heap_intervals/C07_LC0253_MeetingRoomsII.java) | topicwisequestions/T10_Intervals_02_LC0253_MeetingRoomsII |
| C8 | Hard | 23 | [Merge K Sorted Lists](d04_heap_intervals/C08_LC0023_MergeKSortedLists.java) | topicwisequestions/T09_Heap_07_LC0023_MergeKSortedLists |
| C9 | Hard | 295 | [Find Median from Data Stream](d04_heap_intervals/C09_LC0295_FindMedianFromDataStream.java) | external (new) |
| S1 | Medium | 692 | [Top K Frequent Words](d04_heap_intervals/S01_LC0692_TopKFrequentWords.java) | topicwisequestions/T09_Heap_04_LC0692_TopKFrequentWords |
| S2 | Medium | 1882 | [Process Tasks Using Servers](d04_heap_intervals/S02_LC1882_ProcessTasksUsingServers.java) | topicwisequestions/T09_Heap_03_LC1882_ProcessTasksUsingServers |
| S3 | Medium | 1353 | [Maximum Number Of Events That Can Be Attended](d04_heap_intervals/S03_LC1353_MaximumNumberOfEventsThatCanBeAttended.java) | topicwisequestions/T10_Intervals_04_LC1353_MaximumNumberOfEventsThatCanBeAttended |
| S4 | Hard | 1235 | [Maximum Profit In Job Scheduling](d04_heap_intervals/S04_LC1235_MaximumProfitInJobScheduling.java) | topicwisequestions/T10_Intervals_07_LC1235_MaximumProfitInJobScheduling |

## Day 5 · Linked list, tree basics

_Dummy head, fast/slow, reverse; what do children return?_  
Core 9 · Stretch 0

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Easy | 104 | [Maximum Depth of Binary Tree](d05_linkedlist_tree/C01_LC0104_MaximumDepthOfBinaryTree.java) | external (new) |
| C2 | Easy | 226 | [Invert Binary Tree](d05_linkedlist_tree/C02_LC0226_InvertBinaryTree.java) | external (new) |
| C3 | Medium | 2 | [Add Two Numbers](d05_linkedlist_tree/C03_LC0002_AddTwoNumbers.java) | topicwisequestions/T11_LinkedList_01_LC0002_AddTwoNumbers |
| C4 | Medium | 19 | [Remove Nth Node From End Of List](d05_linkedlist_tree/C04_LC0019_RemoveNthNodeFromEndOfList.java) | topicwisequestions/T11_LinkedList_04_LC0019_RemoveNthNodeFromEndOfList |
| C5 | Medium | 92 | [Reverse Linked List II](d05_linkedlist_tree/C05_LC0092_ReverseLinkedListII.java) | topicwisequestions/T11_LinkedList_02_LC0092_ReverseLinkedListII |
| C6 | Medium | 143 | [Reorder List](d05_linkedlist_tree/C06_LC0143_ReorderList.java) | topicwisequestions/T11_LinkedList_03_LC0143_ReorderList |
| C7 | Medium | 142 | [Linked List Cycle II](d05_linkedlist_tree/C07_LC0142_LinkedListCycleII.java) | topicwisequestions/T11_LinkedList_05_LC0142_LinkedListCycleII |
| C8 | Medium | 102 | [Binary Tree Level Order Traversal](d05_linkedlist_tree/C08_LC0102_BinaryTreeLevelOrderTraversal.java) | topicwisequestions/T12_Trees_04_LC0102_BinaryTreeLevelOrderTraversal |
| C9 | Hard | 25 | [Reverse Nodes In K Group](d05_linkedlist_tree/C09_LC0025_ReverseNodesInKGroup.java) | topicwisequestions/T11_LinkedList_09_LC0025_ReverseNodesInKGroup |

## Day 6 · Trees, BST, trie

_Pass info down, return info up; BST order; prefix tree._  
Core 7 · Stretch 1

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Medium | 199 | [Binary Tree Right Side View](d06_tree_bst_trie/C01_LC0199_BinaryTreeRightSideView.java) | topicwisequestions/T12_Trees_03_LC0199_BinaryTreeRightSideView |
| C2 | Medium | 98 | [Validate Binary Search Tree](d06_tree_bst_trie/C02_LC0098_ValidateBinarySearchTree.java) | topicwisequestions/T12_Trees_01_LC0098_ValidateBinarySearchTree |
| C3 | Medium | 235 | [Lowest Common Ancestor Of BST](d06_tree_bst_trie/C03_LC0235_LowestCommonAncestorOfBST.java) | topicwisequestions/T12_Trees_02_LC0235_LowestCommonAncestorOfBST |
| C4 | Medium | 113 | [Path Sum II](d06_tree_bst_trie/C04_LC0113_PathSumII.java) | topicwisequestions/T12_Trees_09_LC0113_PathSumII |
| C5 | Medium | 437 | [Path Sum III](d06_tree_bst_trie/C05_LC0437_PathSumIII.java) | topicwisequestions/T12_Trees_10_LC0437_PathSumIII |
| C6 | Medium | 208 | [Implement Trie (Prefix Tree)](d06_tree_bst_trie/C06_LC0208_ImplementTriePrefixTree.java) | external (new) |
| C7 | Hard | 124 | [Binary Tree Maximum Path Sum](d06_tree_bst_trie/C07_LC0124_BinaryTreeMaximumPathSum.java) | topicwisequestions/T12_Trees_15_LC0124_BinaryTreeMaximumPathSum |
| S1 | Medium | 114 | [Flatten Binary Tree To Linked List](d06_tree_bst_trie/S01_LC0114_FlattenBinaryTreeToLinkedList.java) | topicwisequestions/T12_Trees_13_LC0114_FlattenBinaryTreeToLinkedList |

## Day 7 · Graphs: BFS / DFS, topological sort

_Spot the graph; BFS for fewest steps; dependencies = topo sort._  
Core 9 · Stretch 1

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Medium | 200 | [Number Of Islands](d07_graph_bfs_dfs/C01_LC0200_NumberOfIslands.java) | topicwisequestions/T13_GraphBfsDfs_01_LC0200_NumberOfIslands |
| C2 | Medium | 994 | [Rotting Oranges](d07_graph_bfs_dfs/C02_LC0994_RottingOranges.java) | topicwisequestions/T13_GraphBfsDfs_07_LC0994_RottingOranges |
| C3 | Medium | 133 | [Clone Graph](d07_graph_bfs_dfs/C03_LC0133_CloneGraph.java) | external (new) |
| C4 | Medium | 417 | [Pacific Atlantic Water Flow](d07_graph_bfs_dfs/C04_LC0417_PacificAtlanticWaterFlow.java) | topicwisequestions/T13_GraphBfsDfs_03_LC0417_PacificAtlanticWaterFlow |
| C5 | Medium | 1091 | [Shortest Path In Binary Matrix](d07_graph_bfs_dfs/C05_LC1091_ShortestPathInBinaryMatrix.java) | topicwisequestions/T13_GraphBfsDfs_02_LC1091_ShortestPathInBinaryMatrix |
| C6 | Medium | 130 | [Surrounded Regions](d07_graph_bfs_dfs/C06_LC0130_SurroundedRegions.java) | topicwisequestions/T13_GraphBfsDfs_08_LC0130_SurroundedRegions |
| C7 | Medium | 207 | [Course Schedule](d07_graph_bfs_dfs/C07_LC0207_CourseSchedule.java) | topicwisequestions/T14_TopologicalSort_02_LC0207_CourseSchedule |
| C8 | Medium | 210 | [Course Schedule II](d07_graph_bfs_dfs/C08_LC0210_CourseScheduleII.java) | topicwisequestions/T14_TopologicalSort_01_LC0210_CourseScheduleII |
| C9 | Hard | 127 | [Word Ladder](d07_graph_bfs_dfs/C09_LC0127_WordLadder.java) | topicwisequestions/T13_GraphBfsDfs_13_LC0127_WordLadder |
| S1 | Hard | 269 | [Alien Dictionary](d07_graph_bfs_dfs/S01_LC0269_AlienDictionary.java) | topicwisequestions/T14_TopologicalSort_05_LC0269_AlienDictionary |

## Day 8 · Union-find, Dijkstra, backtracking intro

_Groups, weighted shortest paths; choose / explore / un-choose._  
Core 8 · Stretch 2

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Medium | 547 | [Number Of Provinces](d08_unionfind_dijkstra/C01_LC0547_NumberOfProvinces.java) | topicwisequestions/T13_GraphBfsDfs_04_LC0547_NumberOfProvinces |
| C2 | Medium | 721 | [Accounts Merge](d08_unionfind_dijkstra/C02_LC0721_AccountsMerge.java) | topicwisequestions/T16_UnionFindMST_01_LC0721_AccountsMerge |
| C3 | Medium | 1584 | [Min Cost To Connect All Points](d08_unionfind_dijkstra/C03_LC1584_MinCostToConnectAllPoints.java) | topicwisequestions/T16_UnionFindMST_03_LC1584_MinCostToConnectAllPoints |
| C4 | Medium | 743 | [Network Delay Time](d08_unionfind_dijkstra/C04_LC0743_NetworkDelayTime.java) | topicwisequestions/T15_ShortestPath_01_LC0743_NetworkDelayTime |
| C5 | Medium | 787 | [Cheapest Flights Within K Stops](d08_unionfind_dijkstra/C05_LC0787_CheapestFlightsWithinKStops.java) | topicwisequestions/T15_ShortestPath_03_LC0787_CheapestFlightsWithinKStops |
| C6 | Medium | 78 | [Subsets](d08_unionfind_dijkstra/C06_LC0078_Subsets.java) | topicwisequestions/T17_Backtracking_02_LC0078_Subsets |
| C7 | Medium | 90 | [Subsets II](d08_unionfind_dijkstra/C07_LC0090_SubsetsII.java) | topicwisequestions/T17_Backtracking_07_LC0090_SubsetsII |
| C8 | Medium | 46 | [Permutations](d08_unionfind_dijkstra/C08_LC0046_Permutations.java) | topicwisequestions/T17_Backtracking_09_LC0046_Permutations |
| S1 | Medium | 990 | [Satisfiability Of Equality Equations](d08_unionfind_dijkstra/S01_LC0990_SatisfiabilityOfEqualityEquations.java) | topicwisequestions/T16_UnionFindMST_05_LC0990_SatisfiabilityOfEqualityEquations |
| S2 | Medium | 1631 | [Path With Minimum Effort](d08_unionfind_dijkstra/S02_LC1631_PathWithMinimumEffort.java) | topicwisequestions/T06_BinarySearchOnAnswer_04_LC1631_PathWithMinimumEffort |

## Day 9 · Backtracking, DP introduction

_Prune early, skip duplicates; recursion + memo = DP._  
Core 8 · Stretch 1

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Easy | 70 | [Climbing Stairs](d09_backtracking_dp/C01_LC0070_ClimbingStairs.java) | external (new) |
| C2 | Medium | 39 | [Combination Sum](d09_backtracking_dp/C02_LC0039_CombinationSum.java) | topicwisequestions/T17_Backtracking_06_LC0039_CombinationSum |
| C3 | Medium | 40 | [Combination Sum II](d09_backtracking_dp/C03_LC0040_CombinationSumII.java) | topicwisequestions/T17_Backtracking_08_LC0040_CombinationSumII |
| C4 | Medium | 22 | [Generate Parentheses](d09_backtracking_dp/C04_LC0022_GenerateParentheses.java) | topicwisequestions/T08_StackParsing_04_LC0022_GenerateParentheses |
| C5 | Medium | 17 | [Letter Combinations Of Phone Number](d09_backtracking_dp/C05_LC0017_LetterCombinationsOfPhoneNumber.java) | topicwisequestions/T17_Backtracking_01_LC0017_LetterCombinationsOfPhoneNumber |
| C6 | Medium | 79 | [Word Search](d09_backtracking_dp/C06_LC0079_WordSearch.java) | topicwisequestions/T17_Backtracking_03_LC0079_WordSearch |
| C7 | Medium | 131 | [Palindrome Partitioning](d09_backtracking_dp/C07_LC0131_PalindromePartitioning.java) | topicwisequestions/T17_Backtracking_04_LC0131_PalindromePartitioning |
| C8 | Medium | 198 | [House Robber](d09_backtracking_dp/C08_LC0198_HouseRobber.java) | topicwisequestions/T18_DP1D_02_LC0198_HouseRobber |
| S1 | Hard | 51 | [N Queens](d09_backtracking_dp/S01_LC0051_NQueens.java) | topicwisequestions/T17_Backtracking_11_LC0051_NQueens |

## Day 10 · DP: 1-D, grid, knapsack

_State, meaning, transition, base, answer; loop order matters._  
Core 9 · Stretch 3

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Medium | 213 | [House Robber II](d10_dp_1d_grid/C01_LC0213_HouseRobberII.java) | topicwisequestions/T18_DP1D_09_LC0213_HouseRobberII |
| C2 | Medium | 53 | [Maximum Subarray](d10_dp_1d_grid/C02_LC0053_MaximumSubarray.java) | topicwisequestions/T18_DP1D_01_LC0053_MaximumSubarray |
| C3 | Medium | 152 | [Maximum Product Subarray](d10_dp_1d_grid/C03_LC0152_MaximumProductSubarray.java) | topicwisequestions/T18_DP1D_11_LC0152_MaximumProductSubarray |
| C4 | Medium | 91 | [Decode Ways](d10_dp_1d_grid/C04_LC0091_DecodeWays.java) | topicwisequestions/T18_DP1D_07_LC0091_DecodeWays |
| C5 | Medium | 62 | [Unique Paths](d10_dp_1d_grid/C05_LC0062_UniquePaths.java) | topicwisequestions/T19_DPGrid_03_LC0062_UniquePaths |
| C6 | Medium | 64 | [Minimum Path Sum](d10_dp_1d_grid/C06_LC0064_MinimumPathSum.java) | topicwisequestions/T19_DPGrid_02_LC0064_MinimumPathSum |
| C7 | Medium | 322 | [Coin Change](d10_dp_1d_grid/C07_LC0322_CoinChange.java) | topicwisequestions/T20_DPKnapsack_03_LC0322_CoinChange |
| C8 | Medium | 518 | [Coin Change II](d10_dp_1d_grid/C08_LC0518_CoinChangeII.java) | topicwisequestions/T20_DPKnapsack_02_LC0518_CoinChangeII |
| C9 | Medium | 416 | [Partition Equal Subset Sum](d10_dp_1d_grid/C09_LC0416_PartitionEqualSubsetSum.java) | topicwisequestions/T20_DPKnapsack_01_LC0416_PartitionEqualSubsetSum |
| S1 | Medium | 221 | [Maximal Square](d10_dp_1d_grid/S01_LC0221_MaximalSquare.java) | topicwisequestions/T19_DPGrid_01_LC0221_MaximalSquare |
| S2 | Medium | 279 | [Perfect Squares](d10_dp_1d_grid/S02_LC0279_PerfectSquares.java) | topicwisequestions/T20_DPKnapsack_05_LC0279_PerfectSquares |
| S3 | Hard | 174 | [Dungeon Game](d10_dp_1d_grid/S03_LC0174_DungeonGame.java) | topicwisequestions/T19_DPGrid_04_LC0174_DungeonGame |

## Day 11 · DP on strings, LIS, design

_(i, j) tables, LIS tails; combine structures for O(1) operations._  
Core 7 · Stretch 5

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Medium | 139 | [Word Break](d11_dp_strings_design/C01_LC0139_WordBreak.java) | topicwisequestions/T21_DPStrings_04_LC0139_WordBreak |
| C2 | Medium | 1143 | [Longest Common Subsequence](d11_dp_strings_design/C02_LC1143_LongestCommonSubsequence.java) | topicwisequestions/T21_DPStrings_02_LC1143_LongestCommonSubsequence |
| C3 | Medium | 72 | [Edit Distance](d11_dp_strings_design/C03_LC0072_EditDistance.java) | topicwisequestions/T21_DPStrings_03_LC0072_EditDistance |
| C4 | Medium | 300 | [Longest Increasing Subsequence](d11_dp_strings_design/C04_LC0300_LongestIncreasingSubsequence.java) | external (new) |
| C5 | Medium | 146 | [LRU Cache](d11_dp_strings_design/C05_LC0146_LRUCache.java) | topicwisequestions/T26_Design_01_LC0146_LRUCache |
| C6 | Medium | 155 | [Min Stack](d11_dp_strings_design/C06_LC0155_MinStack.java) | topicwisequestions/T26_Design_02_LC0155_MinStack |
| C7 | Medium | 380 | [Insert Delete Get Random O1](d11_dp_strings_design/C07_LC0380_InsertDeleteGetRandomO1.java) | topicwisequestions/T01_HashMap_03_LC0380_InsertDeleteGetRandomO1 |
| S1 | Medium | 528 | [Random Pick With Weight](d11_dp_strings_design/S01_LC0528_RandomPickWithWeight.java) | topicwisequestions/T26_Design_03_LC0528_RandomPickWithWeight |
| S2 | Hard | 354 | [Russian Doll Envelopes](d11_dp_strings_design/S02_LC0354_RussianDollEnvelopes.java) | topicwisequestions/T21_DPStrings_05_LC0354_RussianDollEnvelopes |
| S3 | Hard | 115 | [Distinct Subsequences](d11_dp_strings_design/S03_LC0115_DistinctSubsequences.java) | topicwisequestions/T21_DPStrings_06_LC0115_DistinctSubsequences |
| S4 | Hard | 10 | [Regular Expression Matching](d11_dp_strings_design/S04_LC0010_RegularExpressionMatching.java) | topicwisequestions/T21_DPStrings_08_LC0010_RegularExpressionMatching |
| S5 | Hard | 460 | [LFU Cache](d11_dp_strings_design/S05_LC0460_LFUCache.java) | topicwisequestions/T26_Design_07_LC0460_LFUCache |

## Day 12 · Greedy, bits, math, matrix

_Prove greedy; XOR tricks; in-place index tricks. Evening: final mock._  
Core 10 · Stretch 12

| # | Level | LC | Problem | Source |
|---|---|---|---|---|
| C1 | Easy | 121 | [Best Time to Buy and Sell Stock](d12_greedy_bits_math/C01_LC0121_BestTimeToBuyAndSellStock.java) | external (new) |
| C2 | Medium | 122 | [Best Time To Buy And Sell Stock II](d12_greedy_bits_math/C02_LC0122_BestTimeToBuyAndSellStockII.java) | topicwisequestions/T23_Greedy_06_LC0122_BestTimeToBuyAndSellStockII |
| C3 | Medium | 55 | [Jump Game](d12_greedy_bits_math/C03_LC0055_JumpGame.java) | topicwisequestions/T23_Greedy_01_LC0055_JumpGame |
| C4 | Medium | 134 | [Gas Station](d12_greedy_bits_math/C04_LC0134_GasStation.java) | topicwisequestions/T23_Greedy_12_LC0134_GasStation |
| C5 | Medium | 621 | [Task Scheduler](d12_greedy_bits_math/C05_LC0621_TaskScheduler.java) | topicwisequestions/T23_Greedy_02_LC0621_TaskScheduler |
| C6 | Medium | 371 | [Sum Of Two Integers](d12_greedy_bits_math/C06_LC0371_SumOfTwoIntegers.java) | topicwisequestions/T24_BitManipulation_01_LC0371_SumOfTwoIntegers |
| C7 | Medium | 50 | [Pow XN](d12_greedy_bits_math/C07_LC0050_PowXN.java) | topicwisequestions/T25_Math_03_LC0050_PowXN |
| C8 | Medium | 48 | [Rotate Image](d12_greedy_bits_math/C08_LC0048_RotateImage.java) | topicwisequestions/T27_Matrix_04_LC0048_RotateImage |
| C9 | Medium | 54 | [Spiral Matrix](d12_greedy_bits_math/C09_LC0054_SpiralMatrix.java) | topicwisequestions/T27_Matrix_03_LC0054_SpiralMatrix |
| C10 | Medium | 73 | [Set Matrix Zeroes](d12_greedy_bits_math/C10_LC0073_SetMatrixZeroes.java) | topicwisequestions/T27_Matrix_05_LC0073_SetMatrixZeroes |
| S1 | Easy | 28 | [Find the Index of the First Occurrence in a String](d12_greedy_bits_math/S01_LC0028_FindTheIndexOfTheFirstOccurrenceInAString.java) | external (new) |
| S2 | Medium | 179 | [Largest Number](d12_greedy_bits_math/S02_LC0179_LargestNumber.java) | topicwisequestions/T23_Greedy_10_LC0179_LargestNumber |
| S3 | Medium | 421 | [Maximum XOR Of Two Numbers In An Array](d12_greedy_bits_math/S03_LC0421_MaximumXOROfTwoNumbersInAnArray.java) | topicwisequestions/T24_BitManipulation_03_LC0421_MaximumXOROfTwoNumbersInAnArray |
| S4 | Medium | 172 | [Factorial Trailing Zeroes](d12_greedy_bits_math/S04_LC0172_FactorialTrailingZeroes.java) | topicwisequestions/T25_Math_04_LC0172_FactorialTrailingZeroes |
| S5 | Medium | 204 | [Count Primes](d12_greedy_bits_math/S05_LC0204_CountPrimes.java) | topicwisequestions/T25_Math_09_LC0204_CountPrimes |
| S6 | Medium | 31 | [Next Permutation](d12_greedy_bits_math/S06_LC0031_NextPermutation.java) | topicwisequestions/T28_ArrayTricks_01_LC0031_NextPermutation |
| S7 | Medium | 189 | [Rotate Array](d12_greedy_bits_math/S07_LC0189_RotateArray.java) | topicwisequestions/T28_ArrayTricks_03_LC0189_RotateArray |
| S8 | Medium | 287 | [Find The Duplicate Number](d12_greedy_bits_math/S08_LC0287_FindTheDuplicateNumber.java) | topicwisequestions/T28_ArrayTricks_02_LC0287_FindTheDuplicateNumber |
| S9 | Medium | 75 | [Sort Colors](d12_greedy_bits_math/S09_LC0075_SortColors.java) | topicwisequestions/T28_ArrayTricks_09_LC0075_SortColors |
| S10 | Medium | 307 | [Range Sum Query - Mutable](d12_greedy_bits_math/S10_LC0307_RangeSumQueryMutable.java) | external (new) |
| S11 | Medium | 877 | [Stone Game](d12_greedy_bits_math/S11_LC0877_StoneGame.java) | topicwisequestions/T22_DPInterval_01_LC0877_StoneGame |
| S12 | Hard | 312 | [Burst Balloons](d12_greedy_bits_math/S12_LC0312_BurstBalloons.java) | topicwisequestions/T22_DPInterval_03_LC0312_BurstBalloons |
