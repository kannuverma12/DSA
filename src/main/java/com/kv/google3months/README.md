# google3months - LeetCode problems, in the order of the source list

One file per problem, named `Q<position>_LC<problem id>_<Title>`. **Position** is the problem's place in your list, so a normal
directory sort walks the list from top to bottom.

Every Java file is a self-contained "editorial": problem statement -> how to recognise the pattern -> edge cases -> several
solutions from brute force to optimal (each with time/space complexity in a comment) -> tips and tricks -> a `main` that cross-checks
every approach (against a brute force and/or known answers). Run any file with its `main`:

    javac --release 8 -d /tmp/out src/main/java/com/kv/google3months/*.java
    java -ea -cp /tmp/out com.kv.google3months.Q042_LC0560_SubarraySumEqualsK

SQL problems (Database tag) are `.sql` files with the same editorial layout and several equivalent queries.

* 248 Java files (all `main`s pass), 9 SQL files, 1 problem not written: slot 154 (LC 3749 is LeetCode Premium - statement not public).
* Every file starts with the OFFICIAL STATEMENT copied from the LeetCode description tab, plus its link.

## Pattern cheat-sheet (slot numbers)

| Pattern / technique | Problems |
|---|---|
| Sliding window (longest / at most k) | Q001, Q025, Q057, Q078, Q190, Q092 |
| Sliding window (shortest) / min window | Q176, Q247, Q225, Q110 |
| Prefix sum + HashMap (count / length) | Q021, Q029, Q042, Q043, Q061, Q144, Q255 |
| Two pointers on sorted data | Q003, Q022, Q199, Q239, Q245, Q251 |
| Binary search on the answer | Q011, Q018, Q017 (via 2333), Q203, Q080, Q070, Q028, Q074 |
| Binary search (classic / rotated / partition) | Q012, Q046, Q069, Q075, Q081, Q115 |
| Monotonic stack / deque | Q016, Q020, Q033, Q039, Q064, Q197, Q227, Q256 |
| Heap / top-k / k-way merge | Q002 (347), Q047, Q062, Q063, Q137, Q169, Q208 |
| Interval problems (sort, sweep, merge) | Q024, Q026, Q044, Q063, Q079, Q121, Q126, Q180, Q226, Q240 |
| Linked list (dummy node, runner, reverse) | Q007, Q056, Q086, Q167, Q209, Q230, Q232, Q241, Q242 |
| Tree DFS / BFS / path state | Q031, Q041, Q065, Q068, Q102, Q160, Q161, Q166, Q172, Q233 |
| Graph BFS / DFS / flood fill | Q015, Q066, Q099, Q136, Q163, Q164, Q253, Q250 |
| Topological sort / DAG | Q037, Q040, Q077, Q117, Q152 |
| Shortest path (Dijkstra / Bellman-Ford) | Q045, Q108, Q131, Q028, Q070, Q080 |
| Union-Find | Q050, Q099, Q103, Q220, Q229, Q174, Q222 |
| MST | Q168 |
| Backtracking | Q009, Q051, Q058, Q088, Q096, Q097, Q158, Q178, Q213, Q221, Q238, Q246 |
| 1D / grid DP | Q008, Q084, Q147, Q151, Q156, Q223, Q219, Q207, Q148, Q228 |
| Two-string DP | Q083, Q114, Q193, Q206 |
| Interval DP | Q237, Q067, Q082 (meet in the middle) |
| Bit manipulation / XOR / AND-OR | Q094, Q184, Q215, Q231, Q236 |
| Math / number theory | Q036, Q090, Q091, Q124, Q179, Q196, Q243 |
| Design | Q072, Q076, Q087, Q118, Q125, Q145, Q201, Q227 |
| Parsing / calculators / state machines | Q030, Q053, Q105, Q120, Q129, Q140, Q216 |
| Parentheses / brackets | Q071, Q073, Q130, Q138, Q177, Q218, Q234 |
| Greedy | Q023, Q038, Q127, Q183, Q211, Q217, Q258 |
| Matrix simulation | Q014, Q095, Q159, Q202 |
| SQL | Q123, Q191, Q195, Q198, Q244, Q248, Q249, Q252, Q257 |

## Index (list order)

| # | LC | Problem | Type |
|---|---|---|---|
| 1 | 3 | [Longest Substring Without Repeating](Q001_LC0003_LongestSubstringWithoutRepeating.java) | Java |
| 2 | 347 | [Top KFrequent Elements](Q002_LC0347_TopKFrequentElements.java) | Java |
| 3 | 15 | [Three Sum](Q003_LC0015_ThreeSum.java) | Java |
| 4 | 49 | [Group Anagrams](Q004_LC0049_GroupAnagrams.java) | Java |
| 5 | 3871 | [Count Commas In Range II](Q005_LC3871_CountCommasInRangeII.java) | Java |
| 6 | 128 | [Longest Consecutive Sequence](Q006_LC0128_LongestConsecutiveSequence.java) | Java |
| 7 | 2 | [Add Two Numbers](Q007_LC0002_AddTwoNumbers.java) | Java |
| 8 | 53 | [Maximum Subarray](Q008_LC0053_MaximumSubarray.java) | Java |
| 9 | 17 | [Letter Combinations Of Phone Number](Q009_LC0017_LetterCombinationsOfPhoneNumber.java) | Java |
| 10 | 42 | [Trapping Rain Water](Q010_LC0042_TrappingRainWater.java) | Java |
| 11 | 875 | [Koko Eating Bananas](Q011_LC0875_KokoEatingBananas.java) | Java |
| 12 | 4 | [Median Of Two Sorted Arrays](Q012_LC0004_MedianOfTwoSortedArrays.java) | Java |
| 13 | 5 | [Longest Palindromic Substring](Q013_LC0005_LongestPalindromicSubstring.java) | Java |
| 14 | 6 | [Zigzag Conversion](Q014_LC0006_ZigzagConversion.java) | Java |
| 15 | 200 | [Number Of Islands](Q015_LC0200_NumberOfIslands.java) | Java |
| 16 | 739 | [Daily Temperatures](Q016_LC0739_DailyTemperatures.java) | Java |
| 17 | 2333 | [Minimum Sum Of Squared Difference](Q017_LC2333_MinimumSumOfSquaredDifference.java) | Java |
| 18 | 410 | [Split Array Largest Sum](Q018_LC0410_SplitArrayLargestSum.java) | Java |
| 19 | 354 | [Russian Doll Envelopes](Q019_LC0354_RussianDollEnvelopes.java) | Java |
| 20 | 239 | [Sliding Window Maximum](Q020_LC0239_SlidingWindowMaximum.java) | Java |
| 21 | 525 | [Contiguous Array](Q021_LC0525_ContiguousArray.java) | Java |
| 22 | 11 | [Container With Most Water](Q022_LC0011_ContainerWithMostWater.java) | Java |
| 23 | 55 | [Jump Game](Q023_LC0055_JumpGame.java) | Java |
| 24 | 56 | [Merge Intervals](Q024_LC0056_MergeIntervals.java) | Java |
| 25 | 424 | [Longest Repeating Character Replacement](Q025_LC0424_LongestRepeatingCharacterReplacement.java) | Java |
| 26 | 253 | [Meeting Rooms II](Q026_LC0253_MeetingRoomsII.java) | Java |
| 27 | 7 | [Reverse Integer](Q027_LC0007_ReverseInteger.java) | Java |
| 28 | 2812 | [Find The Safest Path In AGrid](Q028_LC2812_FindTheSafestPathInAGrid.java) | Java |
| 29 | 3026 | [Maximum Good Subarray Sum](Q029_LC3026_MaximumGoodSubarraySum.java) | Java |
| 30 | 8 | [String To Integer Atoi](Q030_LC0008_StringToIntegerAtoi.java) | Java |
| 31 | 98 | [Validate Binary Search Tree](Q031_LC0098_ValidateBinarySearchTree.java) | Java |
| 32 | 2337 | [Move Pieces To Obtain AString](Q032_LC2337_MovePiecesToObtainAString.java) | Java |
| 33 | 84 | [Largest Rectangle In Histogram](Q033_LC0084_LargestRectangleInHistogram.java) | Java |
| 34 | 1044 | [Longest Duplicate Substring](Q034_LC1044_LongestDuplicateSubstring.java) | Java |
| 35 | 221 | [Maximal Square](Q035_LC0221_MaximalSquare.java) | Java |
| 36 | 50 | [Pow XN](Q036_LC0050_PowXN.java) | Java |
| 37 | 210 | [Course Schedule II](Q037_LC0210_CourseScheduleII.java) | Java |
| 38 | 621 | [Task Scheduler](Q038_LC0621_TaskScheduler.java) | Java |
| 39 | 1944 | [Number Of Visible People In AQueue](Q039_LC1944_NumberOfVisiblePeopleInAQueue.java) | Java |
| 40 | 207 | [Course Schedule](Q040_LC0207_CourseSchedule.java) | Java |
| 41 | 235 | [Lowest Common Ancestor Of BST](Q041_LC0235_LowestCommonAncestorOfBST.java) | Java |
| 42 | 560 | [Subarray Sum Equals K](Q042_LC0560_SubarraySumEqualsK.java) | Java |
| 43 | 523 | [Continuous Subarray Sum](Q043_LC0523_ContinuousSubarraySum.java) | Java |
| 44 | 2402 | [Meeting Rooms III](Q044_LC2402_MeetingRoomsIII.java) | Java |
| 45 | 743 | [Network Delay Time](Q045_LC0743_NetworkDelayTime.java) | Java |
| 46 | 34 | [Find First And Last Position In Sorted Array](Q046_LC0034_FindFirstAndLastPositionInSortedArray.java) | Java |
| 47 | 215 | [Kth Largest Element In An Array](Q047_LC0215_KthLargestElementInAnArray.java) | Java |
| 48 | 462 | [Minimum Moves To Equal Array Elements II](Q048_LC0462_MinimumMovesToEqualArrayElementsII.java) | Java |
| 49 | 416 | [Partition Equal Subset Sum](Q049_LC0416_PartitionEqualSubsetSum.java) | Java |
| 50 | 721 | [Accounts Merge](Q050_LC0721_AccountsMerge.java) | Java |
| 51 | 78 | [Subsets](Q051_LC0078_Subsets.java) | Java |
| 52 | 1091 | [Shortest Path In Binary Matrix](Q052_LC1091_ShortestPathInBinaryMatrix.java) | Java |
| 53 | 150 | [Evaluate Reverse Polish Notation](Q053_LC0150_EvaluateReversePolishNotation.java) | Java |
| 54 | 713 | [Subarray Product Less Than K](Q054_LC0713_SubarrayProductLessThanK.java) | Java |
| 55 | 31 | [Next Permutation](Q055_LC0031_NextPermutation.java) | Java |
| 56 | 25 | [Reverse Nodes In KGroup](Q056_LC0025_ReverseNodesInKGroup.java) | Java |
| 57 | 904 | [Fruit Into Baskets](Q057_LC0904_FruitIntoBaskets.java) | Java |
| 58 | 51 | [NQueens](Q058_LC0051_NQueens.java) | Java |
| 59 | 287 | [Find The Duplicate Number](Q059_LC0287_FindTheDuplicateNumber.java) | Java |
| 60 | 189 | [Rotate Array](Q060_LC0189_RotateArray.java) | Java |
| 61 | 930 | [Binary Subarrays With Sum](Q061_LC0930_BinarySubarraysWithSum.java) | Java |
| 62 | 23 | [Merge KSorted Lists](Q062_LC0023_MergeKSortedLists.java) | Java |
| 63 | 759 | [Employee Free Time](Q063_LC0759_EmployeeFreeTime.java) | Java |
| 64 | 402 | [Remove KDigits](Q064_LC0402_RemoveKDigits.java) | Java |
| 65 | 199 | [Binary Tree Right Side View](Q065_LC0199_BinaryTreeRightSideView.java) | Java |
| 66 | 417 | [Pacific Atlantic Water Flow](Q066_LC0417_PacificAtlanticWaterFlow.java) | Java |
| 67 | 1478 | [Allocate Mailboxes](Q067_LC1478_AllocateMailboxes.java) | Java |
| 68 | 102 | [Binary Tree Level Order Traversal](Q068_LC0102_BinaryTreeLevelOrderTraversal.java) | Java |
| 69 | 162 | [Find Peak Element](Q069_LC0162_FindPeakElement.java) | Java |
| 70 | 778 | [Swim In Rising Water](Q070_LC0778_SwimInRisingWater.java) | Java |
| 71 | 856 | [Score Of Parentheses](Q071_LC0856_ScoreOfParentheses.java) | Java |
| 72 | 380 | [Insert Delete Get Random O1](Q072_LC0380_InsertDeleteGetRandomO1.java) | Java |
| 73 | 1190 | [Reverse Substrings Between Each Pair Of Parentheses](Q073_LC1190_ReverseSubstringsBetweenEachPairOfParentheses.java) | Java |
| 74 | 1970 | [Last Day Where You Can Still Cross](Q074_LC1970_LastDayWhereYouCanStillCross.java) | Java |
| 75 | 33 | [Search In Rotated Sorted Array](Q075_LC0033_SearchInRotatedSortedArray.java) | Java |
| 76 | 146 | [LRUCache](Q076_LC0146_LRUCache.java) | Java |
| 77 | 329 | [Longest Increasing Path In AMatrix](Q077_LC0329_LongestIncreasingPathInAMatrix.java) | Java |
| 78 | 1004 | [Max Consecutive Ones III](Q078_LC1004_MaxConsecutiveOnesIII.java) | Java |
| 79 | 1235 | [Maximum Profit In Job Scheduling](Q079_LC1235_MaximumProfitInJobScheduling.java) | Java |
| 80 | 1631 | [Path With Minimum Effort](Q080_LC1631_PathWithMinimumEffort.java) | Java |
| 81 | 153 | [Find Minimum In Rotated Sorted Array](Q081_LC0153_FindMinimumInRotatedSortedArray.java) | Java |
| 82 | 2035 | [Partition Array Into Two Arrays To Minimize Sum Difference](Q082_LC2035_PartitionArrayIntoTwoArraysToMinimizeSumDifference.java) | Java |
| 83 | 115 | [Distinct Subsequences](Q083_LC0115_DistinctSubsequences.java) | Java |
| 84 | 198 | [House Robber](Q084_LC0198_HouseRobber.java) | Java |
| 85 | 3524 | [Find XValue Of Array I](Q085_LC3524_FindXValueOfArrayI.java) | Java |
| 86 | 92 | [Reverse Linked List II](Q086_LC0092_ReverseLinkedListII.java) | Java |
| 87 | 155 | [Min Stack](Q087_LC0155_MinStack.java) | Java |
| 88 | 22 | [Generate Parentheses](Q088_LC0022_GenerateParentheses.java) | Java |
| 89 | 41 | [First Missing Positive](Q089_LC0041_FirstMissingPositive.java) | Java |
| 90 | 172 | [Factorial Trailing Zeroes](Q090_LC0172_FactorialTrailingZeroes.java) | Java |
| 91 | 29 | [Divide Two Integers](Q091_LC0029_DivideTwoIntegers.java) | Java |
| 92 | 1658 | [Minimum Operations To Reduce XTo Zero](Q092_LC1658_MinimumOperationsToReduceXToZero.java) | Java |
| 93 | 835 | [Image Overlap](Q093_LC0835_ImageOverlap.java) | Java |
| 94 | 371 | [Sum Of Two Integers](Q094_LC0371_SumOfTwoIntegers.java) | Java |
| 95 | 54 | [Spiral Matrix](Q095_LC0054_SpiralMatrix.java) | Java |
| 96 | 79 | [Word Search](Q096_LC0079_WordSearch.java) | Java |
| 97 | 131 | [Palindrome Partitioning](Q097_LC0131_PalindromePartitioning.java) | Java |
| 98 | 528 | [Random Pick With Weight](Q098_LC0528_RandomPickWithWeight.java) | Java |
| 99 | 547 | [Number Of Provinces](Q099_LC0547_NumberOfProvinces.java) | Java |
| 100 | 912 | [Sort An Array](Q100_LC0912_SortAnArray.java) | Java |
| 101 | 302 | [Smallest Rectangle Enclosing Black Pixels](Q101_LC0302_SmallestRectangleEnclosingBlackPixels.java) | Java |
| 102 | 1448 | [Count Good Nodes In Binary Tree](Q102_LC1448_CountGoodNodesInBinaryTree.java) | Java |
| 103 | 261 | [Graph Valid Tree](Q103_LC0261_GraphValidTree.java) | Java |
| 104 | 419 | [Battleships In ABoard](Q104_LC0419_BattleshipsInABoard.java) | Java |
| 105 | 772 | [Basic Calculator III](Q105_LC0772_BasicCalculatorIII.java) | Java |
| 106 | 3970 | [Shortest Path With At Most K Consecutive Identical Characters](Q106_LC3970_ShortestPathWithAtMostKConsecutiveIdenticalCharacters.java) | Java |
| 107 | 332 | [Reconstruct Itinerary](Q107_LC0332_ReconstructItinerary.java) | Java |
| 108 | 787 | [Cheapest Flights Within KStops](Q108_LC0787_CheapestFlightsWithinKStops.java) | Java |
| 109 | 2101 | [Detonate The Maximum Bombs](Q109_LC2101_DetonateTheMaximumBombs.java) | Java |
| 110 | 30 | [Substring With Concatenation Of All Words](Q110_LC0030_SubstringWithConcatenationOfAllWords.java) | Java |
| 111 | 1911 | [Maximum Alternating Subsequence Sum](Q111_LC1911_MaximumAlternatingSubsequenceSum.java) | Java |
| 112 | 220 | [Contains Duplicate III](Q112_LC0220_ContainsDuplicateIII.java) | Java |
| 113 | 1048 | [Longest String Chain](Q113_LC1048_LongestStringChain.java) | Java |
| 114 | 1143 | [Longest Common Subsequence](Q114_LC1143_LongestCommonSubsequence.java) | Java |
| 115 | 74 | [Search A2 DMatrix](Q115_LC0074_SearchA2DMatrix.java) | Java |
| 116 | 164 | [Maximum Gap](Q116_LC0164_MaximumGap.java) | Java |
| 117 | 269 | [Alien Dictionary](Q117_LC0269_AlienDictionary.java) | Java |
| 118 | 715 | [Range Module](Q118_LC0715_RangeModule.java) | Java |
| 119 | 1218 | [Longest Arithmetic Subsequence Of Given Difference](Q119_LC1218_LongestArithmeticSubsequenceOfGivenDifference.java) | Java |
| 120 | 224 | [Basic Calculator](Q120_LC0224_BasicCalculator.java) | Java |
| 121 | 1943 | [Describe The Painting](Q121_LC1943_DescribeThePainting.java) | Java |
| 122 | 2916 | [Subarrays Distinct Element Sum Of Squares II](Q122_LC2916_SubarraysDistinctElementSumOfSquaresII.java) | Java |
| 123 | 180 | [Consecutive Numbers](Q123_LC0180_ConsecutiveNumbers.sql) | SQL |
| 124 | 1922 | [Count Good Numbers](Q124_LC1922_CountGoodNumbers.java) | Java |
| 125 | 460 | [LFUCache](Q125_LC0460_LFUCache.java) | Java |
| 126 | 1353 | [Maximum Number Of Events That Can Be Attended](Q126_LC1353_MaximumNumberOfEventsThatCanBeAttended.java) | Java |
| 127 | 151 | [Reverse Words In AString](Q127_LC0151_ReverseWordsInAString.java) | Java |
| 128 | 174 | [Dungeon Game](Q128_LC0174_DungeonGame.java) | Java |
| 129 | 394 | [Decode String](Q129_LC0394_DecodeString.java) | Java |
| 130 | 921 | [Minimum Add To Make Parentheses Valid](Q130_LC0921_MinimumAddToMakeParenthesesValid.java) | Java |
| 131 | 1514 | [Path With Maximum Probability](Q131_LC1514_PathWithMaximumProbability.java) | Java |
| 132 | 3738 | [Longest Non Decreasing Subarray After Replacing At Most One Element](Q132_LC3738_LongestNonDecreasingSubarrayAfterReplacingAtMostOneElement.java) | Java |
| 133 | 3863 | [Minimum Operations To Sort A String](Q133_LC3863_MinimumOperationsToSortAString.java) | Java |
| 134 | 3886 | [Sum Of Sortable Integers](Q134_LC3886_SumOfSortableIntegers.java) | Java |
| 135 | 91 | [Decode Ways](Q135_LC0091_DecodeWays.java) | Java |
| 136 | 994 | [Rotting Oranges](Q136_LC0994_RottingOranges.java) | Java |
| 137 | 1882 | [Process Tasks Using Servers](Q137_LC1882_ProcessTasksUsingServers.java) | Java |
| 138 | 678 | [Valid Parenthesis String](Q138_LC0678_ValidParenthesisString.java) | Java |
| 139 | 698 | [Partition To KEqual Sum Subsets](Q139_LC0698_PartitionToKEqualSumSubsets.java) | Java |
| 140 | 736 | [Parse Lisp Expression](Q140_LC0736_ParseLispExpression.java) | Java |
| 141 | 1186 | [Maximum Subarray Sum With One Deletion](Q141_LC1186_MaximumSubarraySumWithOneDeletion.java) | Java |
| 142 | 1483 | [Kth Ancestor Of ATree Node](Q142_LC1483_KthAncestorOfATreeNode.java) | Java |
| 143 | 4085 | [Find Root Of A Colored Tree](Q143_LC4085_FindRootOfAColoredTree.java) | Java |
| 144 | 974 | [Subarray Sums Divisible By K](Q144_LC0974_SubarraySumsDivisibleByK.java) | Java |
| 145 | 981 | [Time Based Key Value Store](Q145_LC0981_TimeBasedKeyValueStore.java) | Java |
| 146 | 127 | [Word Ladder](Q146_LC0127_WordLadder.java) | Java |
| 147 | 213 | [House Robber II](Q147_LC0213_HouseRobberII.java) | Java |
| 148 | 518 | [Coin Change II](Q148_LC0518_CoinChangeII.java) | Java |
| 149 | 833 | [Find And Replace In String](Q149_LC0833_FindAndReplaceInString.java) | Java |
| 150 | 932 | [Beautiful Array](Q150_LC0932_BeautifulArray.java) | Java |
| 151 | 64 | [Minimum Path Sum](Q151_LC0064_MinimumPathSum.java) | Java |
| 152 | 310 | [Minimum Height Trees](Q152_LC0310_MinimumHeightTrees.java) | Java |
| 153 | 701 | [Insert Into ABinary Search Tree](Q153_LC0701_InsertIntoABinarySearchTree.java) | Java |
| 154 | 3749 | _not written - statement unknown to me; send it and I will add it_ | - |
| 155 | 38 | [Count And Say](Q155_LC0038_CountAndSay.java) | Java |
| 156 | 122 | [Best Time To Buy And Sell Stock II](Q156_LC0122_BestTimeToBuyAndSellStockII.java) | Java |
| 157 | 149 | [Max Points On ALine](Q157_LC0149_MaxPointsOnALine.java) | Java |
| 158 | 39 | [Combination Sum](Q158_LC0039_CombinationSum.java) | Java |
| 159 | 48 | [Rotate Image](Q159_LC0048_RotateImage.java) | Java |
| 160 | 124 | [Binary Tree Maximum Path Sum](Q160_LC0124_BinaryTreeMaximumPathSum.java) | Java |
| 161 | 1676 | [Lowest Common Ancestor Of ABinary Tree IV](Q161_LC1676_LowestCommonAncestorOfABinaryTreeIV.java) | Java |
| 162 | 443 | [String Compression](Q162_LC0443_StringCompression.java) | Java |
| 163 | 827 | [Making ALarge Island](Q163_LC0827_MakingALargeIsland.java) | Java |
| 164 | 130 | [Surrounded Regions](Q164_LC0130_SurroundedRegions.java) | Java |
| 165 | 940 | [Distinct Subsequences II](Q165_LC0940_DistinctSubsequencesII.java) | Java |
| 166 | 113 | [Path Sum II](Q166_LC0113_PathSumII.java) | Java |
| 167 | 143 | [Reorder List](Q167_LC0143_ReorderList.java) | Java |
| 168 | 1584 | [Min Cost To Connect All Points](Q168_LC1584_MinCostToConnectAllPoints.java) | Java |
| 169 | 692 | [Top KFrequent Words](Q169_LC0692_TopKFrequentWords.java) | Java |
| 170 | 3876 | [Construct Uniform Parity Array II](Q170_LC3876_ConstructUniformParityArrayII.java) | Java |
| 171 | 3904 | [Smallest Stable Index II](Q171_LC3904_SmallestStableIndexII.java) | Java |
| 172 | 437 | [Path Sum III](Q172_LC0437_PathSumIII.java) | Java |
| 173 | 3331 | [Find Subtree Sizes After Changes](Q173_LC3331_FindSubtreeSizesAfterChanges.java) | Java |
| 174 | 3532 | [Path Existence Queries In AGraph I](Q174_LC3532_PathExistenceQueriesInAGraphI.java) | Java |
| 175 | 3625 | [Count Number Of Trapezoids II](Q175_LC3625_CountNumberOfTrapezoidsII.java) | Java |
| 176 | 209 | [Minimum Size Subarray Sum](Q176_LC0209_MinimumSizeSubarraySum.java) | Java |
| 177 | 1111 | [Maximum Nesting Depth Of Two Valid Parentheses Strings](Q177_LC1111_MaximumNestingDepthOfTwoValidParenthesesStrings.java) | Java |
| 178 | 90 | [Subsets II](Q178_LC0090_SubsetsII.java) | Java |
| 179 | 1621 | [Number Of Sets Of KNon Overlapping Line Segments](Q179_LC1621_NumberOfSetsOfKNonOverlappingLineSegments.java) | Java |
| 180 | 57 | [Insert Interval](Q180_LC0057_InsertInterval.java) | Java |
| 181 | 3727 | [Maximum Alternating Sum Of Squares](Q181_LC3727_MaximumAlternatingSumOfSquares.java) | Java |
| 182 | 3723 | [Maximize Sum Of Squares Of Digits](Q182_LC3723_MaximizeSumOfSquaresOfDigits.java) | Java |
| 183 | 179 | [Largest Number](Q183_LC0179_LargestNumber.java) | Java |
| 184 | 3644 | [Maximum KTo Sort APermutation](Q184_LC3644_MaximumKToSortAPermutation.java) | Java |
| 185 | 238 | [Product Of Array Except Self](Q185_LC0238_ProductOfArrayExceptSelf.java) | Java |
| 186 | 451 | [Sort Characters By Frequency](Q186_LC0451_SortCharactersByFrequency.java) | Java |
| 187 | 1307 | [Verbal Arithmetic Puzzle](Q187_LC1307_VerbalArithmeticPuzzle.java) | Java |
| 188 | 75 | [Sort Colors](Q188_LC0075_SortColors.java) | Java |
| 189 | 918 | [Maximum Sum Circular Subarray](Q189_LC0918_MaximumSumCircularSubarray.java) | Java |
| 190 | 1838 | [Frequency Of The Most Frequent Element](Q190_LC1838_FrequencyOfTheMostFrequentElement.java) | Java |
| 191 | 1193 | [Monthly Transactions I](Q191_LC1193_MonthlyTransactionsI.sql) | SQL |
| 192 | 229 | [Majority Element II](Q192_LC0229_MajorityElementII.java) | Java |
| 193 | 10 | [Regular Expression Matching](Q193_LC0010_RegularExpressionMatching.java) | Java |
| 194 | 152 | [Maximum Product Subarray](Q194_LC0152_MaximumProductSubarray.java) | Java |
| 195 | 184 | [Department Highest Salary](Q195_LC0184_DepartmentHighestSalary.sql) | SQL |
| 196 | 12 | [Integer To Roman](Q196_LC0012_IntegerToRoman.java) | Java |
| 197 | 503 | [Next Greater Element II](Q197_LC0503_NextGreaterElementII.java) | Java |
| 198 | 178 | [Rank Scores](Q198_LC0178_RankScores.sql) | SQL |
| 199 | 167 | [Two Sum IIInput Array Is Sorted](Q199_LC0167_TwoSumIIInputArrayIsSorted.java) | Java |
| 200 | 1192 | [Critical Connections In ANetwork](Q200_LC1192_CriticalConnectionsInANetwork.java) | Java |
| 201 | 707 | [Design Linked List](Q201_LC0707_DesignLinkedList.java) | Java |
| 202 | 73 | [Set Matrix Zeroes](Q202_LC0073_SetMatrixZeroes.java) | Java |
| 203 | 1011 | [Capacity To Ship Packages Within DDays](Q203_LC1011_CapacityToShipPackagesWithinDDays.java) | Java |
| 204 | 2747 | [Count Zero Request Servers](Q204_LC2747_CountZeroRequestServers.java) | Java |
| 205 | 3420 | [Count Non Decreasing Subarrays After KOperations](Q205_LC3420_CountNonDecreasingSubarraysAfterKOperations.java) | Java |
| 206 | 72 | [Edit Distance](Q206_LC0072_EditDistance.java) | Java |
| 207 | 322 | [Coin Change](Q207_LC0322_CoinChange.java) | Java |
| 208 | 1801 | [Number Of Orders In The Backlog](Q208_LC1801_NumberOfOrdersInTheBacklog.java) | Java |
| 209 | 19 | [Remove Nth Node From End Of List](Q209_LC0019_RemoveNthNodeFromEndOfList.java) | Java |
| 210 | 655 | [Print Binary Tree](Q210_LC0655_PrintBinaryTree.java) | Java |
| 211 | 1405 | [Longest Happy String](Q211_LC1405_LongestHappyString.java) | Java |
| 212 | 1014 | [Best Sightseeing Pair](Q212_LC1014_BestSightseeingPair.java) | Java |
| 213 | 40 | [Combination Sum II](Q213_LC0040_CombinationSumII.java) | Java |
| 214 | 442 | [Find All Duplicates In An Array](Q214_LC0442_FindAllDuplicatesInAnArray.java) | Java |
| 215 | 2897 | [Apply Operations On Array To Maximize Sum Of Squares](Q215_LC2897_ApplyOperationsOnArrayToMaximizeSumOfSquares.java) | Java |
| 216 | 65 | [Valid Number](Q216_LC0065_ValidNumber.java) | Java |
| 217 | 134 | [Gas Station](Q217_LC0134_GasStation.java) | Java |
| 218 | 1541 | [Minimum Insertions To Balance AParentheses String](Q218_LC1541_MinimumInsertionsToBalanceAParenthesesString.java) | Java |
| 219 | 1155 | [Number Of Dice Rolls With Target Sum](Q219_LC1155_NumberOfDiceRollsWithTargetSum.java) | Java |
| 220 | 990 | [Satisfiability Of Equality Equations](Q220_LC0990_SatisfiabilityOfEqualityEquations.java) | Java |
| 221 | 37 | [Sudoku Solver](Q221_LC0037_SudokuSolver.java) | Java |
| 222 | 765 | [Couples Holding Hands](Q222_LC0765_CouplesHoldingHands.java) | Java |
| 223 | 62 | [Unique Paths](Q223_LC0062_UniquePaths.java) | Java |
| 224 | 139 | [Word Break](Q224_LC0139_WordBreak.java) | Java |
| 225 | 438 | [Find All Anagrams In AString](Q225_LC0438_FindAllAnagramsInAString.java) | Java |
| 226 | 3414 | [Maximum Score Of Non Overlapping Intervals](Q226_LC3414_MaximumScoreOfNonOverlappingIntervals.java) | Java |
| 227 | 901 | [Online Stock Span](Q227_LC0901_OnlineStockSpan.java) | Java |
| 228 | 279 | [Perfect Squares](Q228_LC0279_PerfectSquares.java) | Java |
| 229 | 1101 | [The Earliest Moment When Everyone Become Friends](Q229_LC1101_TheEarliestMomentWhenEveryoneBecomeFriends.java) | Java |
| 230 | 142 | [Linked List Cycle II](Q230_LC0142_LinkedListCycleII.java) | Java |
| 231 | 421 | [Maximum XOROf Two Numbers In An Array](Q231_LC0421_MaximumXOROfTwoNumbersInAnArray.java) | Java |
| 232 | 61 | [Rotate List](Q232_LC0061_RotateList.java) | Java |
| 233 | 114 | [Flatten Binary Tree To Linked List](Q233_LC0114_FlattenBinaryTreeToLinkedList.java) | Java |
| 234 | 32 | [Longest Valid Parentheses](Q234_LC0032_LongestValidParentheses.java) | Java |
| 235 | 877 | [Stone Game](Q235_LC0877_StoneGame.java) | Java |
| 236 | 3882 | [Minimum XORPath In AGrid](Q236_LC3882_MinimumXORPathInAGrid.java) | Java |
| 237 | 312 | [Burst Balloons](Q237_LC0312_BurstBalloons.java) | Java |
| 238 | 46 | [Permutations](Q238_LC0046_Permutations.java) | Java |
| 239 | 16 | [Three Sum Closest](Q239_LC0016_ThreeSumClosest.java) | Java |
| 240 | 1520 | [Maximum Number Of Non Overlapping Substrings](Q240_LC1520_MaximumNumberOfNonOverlappingSubstrings.java) | Java |
| 241 | 237 | [Delete Node In ALinked List](Q241_LC0237_DeleteNodeInALinkedList.java) | Java |
| 242 | 328 | [Odd Even Linked List](Q242_LC0328_OddEvenLinkedList.java) | Java |
| 243 | 204 | [Count Primes](Q243_LC0204_CountPrimes.java) | Java |
| 244 | 1164 | [Product Price At AGiven Date](Q244_LC1164_ProductPriceAtAGivenDate.sql) | SQL |
| 245 | 18 | [Four Sum](Q245_LC0018_FourSum.java) | Java |
| 246 | 47 | [Permutations II](Q246_LC0047_PermutationsII.java) | Java |
| 247 | 76 | [Minimum Window Substring](Q247_LC0076_MinimumWindowSubstring.java) | Java |
| 248 | 176 | [Second Highest Salary](Q248_LC0176_SecondHighestSalary.sql) | SQL |
| 249 | 262 | [Trips And Users](Q249_LC0262_TripsAndUsers.sql) | SQL |
| 250 | 785 | [Is Graph Bipartite](Q250_LC0785_IsGraphBipartite.java) | Java |
| 251 | 826 | [Most Profit Assigning Work](Q251_LC0826_MostProfitAssigningWork.java) | Java |
| 252 | 1174 | [Immediate Food Delivery II](Q252_LC1174_ImmediateFoodDeliveryII.sql) | SQL |
| 253 | 1254 | [Number Of Closed Islands](Q253_LC1254_NumberOfClosedIslands.java) | Java |
| 254 | 1567 | [Maximum Length Of Subarray With Positive Product](Q254_LC1567_MaximumLengthOfSubarrayWithPositiveProduct.java) | Java |
| 255 | 1590 | [Make Sum Divisible By P](Q255_LC1590_MakeSumDivisibleByP.java) | Java |
| 256 | 1793 | [Maximum Score Of AGood Subarray](Q256_LC1793_MaximumScoreOfAGoodSubarray.java) | Java |
| 257 | 1934 | [Confirmation Rate](Q257_LC1934_ConfirmationRate.sql) | SQL |
| 258 | 2091 | [Removing Minimum And Maximum From Array](Q258_LC2091_RemovingMinimumAndMaximumFromArray.java) | Java |
