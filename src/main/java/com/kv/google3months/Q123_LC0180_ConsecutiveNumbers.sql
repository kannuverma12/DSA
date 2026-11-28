/*
 * =====================================================================================
 * Q123 | LeetCode 180 - Consecutive Numbers   [Medium]   (DATABASE)
 * Topics: Database, Window functions, Self join
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 180 - Consecutive Numbers)
 *   https://leetcode.com/problems/consecutive-numbers/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Logs
 *
 *   +-------------+---------+
 *   | Column Name | Type    |
 *   +-------------+---------+
 *   | id          | int     |
 *   | num         | varchar |
 *   +-------------+---------+
 *   In SQL, id is the primary key for this table.
 *   id is an autoincrement column starting from 1.
 *
 *   Find all numbers that appear at least three times consecutively.
 *
 *   Return the result table in any order.
 *
 *   The result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Logs table:
 *   +----+-----+
 *   | id | num |
 *   +----+-----+
 *   | 1  | 1   |
 *   | 2  | 1   |
 *   | 3  | 1   |
 *   | 4  | 2   |
 *   | 5  | 1   |
 *   | 6  | 2   |
 *   | 7  | 2   |
 *   +----+-----+
 *   Output:
 *   +-----------------+
 *   | ConsecutiveNums |
 *   +-----------------+
 *   | 1               |
 *   +-----------------+
 *   Explanation: 1 is the only number that appears consecutively for at least three times.
 *
 * TABLE
 *   Logs(id int PRIMARY KEY, num varchar)    -- id is auto-increment, so ids are consecutive
 *
 * PROBLEM
 *   Find all numbers that appear AT LEAST THREE TIMES CONSECUTIVELY (in consecutive id order).
 *   Return them in a column named ConsecutiveNums (any order, each number once).
 *
 *   Example: ids/nums = (1,1) (2,1) (3,1) (4,2) (5,1) (6,2) (7,2)   ->  ConsecutiveNums = 1
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- "runs of equal values" / "look at neighbouring rows"
 *   Three ways, from the most explicit to the most general:
 *     (a) SELF JOIN 3 times on id, id+1, id+2                 -> simplest to read, fixed run length (3)
 *     (b) WINDOW FUNCTIONS LAG/LEAD to peek at neighbours      -> same idea, no join
 *     (c) GAPS-AND-ISLANDS: row_number difference identifies each run (works for ANY run length N)
 *
 * STEP 2: EDGE CASES
 *   - ids may NOT be consecutive in other variants (use ROW_NUMBER instead of id +- 1)
 *   - the same number can form several runs -> use DISTINCT in the result
 *   - only 1 or 2 rows in the table -> empty result
 *   - NULL nums (comparison with NULL is never true - decide whether to treat them as a run)
 * =====================================================================================
 */

-- APPROACH 1: Triple self-join (assumes consecutive ids).
-- Time: O(n) with the PK index on id   Space: O(1) extra
SELECT DISTINCT l1.num AS ConsecutiveNums
FROM Logs l1
JOIN Logs l2 ON l2.id = l1.id + 1 AND l2.num = l1.num
JOIN Logs l3 ON l3.id = l1.id + 2 AND l3.num = l1.num;

-- APPROACH 2: LAG / LEAD window functions (no join, one scan after sorting by id).
-- Time: O(n log n) for the window sort (or O(n) if id order is already indexed)
SELECT DISTINCT num AS ConsecutiveNums
FROM (
    SELECT num,
           LAG(num, 1)  OVER (ORDER BY id) AS prev1,
           LAG(num, 2)  OVER (ORDER BY id) AS prev2
    FROM Logs
) t
WHERE num = prev1 AND num = prev2;

-- APPROACH 3 (MOST GENERAL): Gaps and islands. Two ROW_NUMBERs partitioned differently give a constant
-- "island key" (rn_all - rn_per_num) for each run of identical numbers, regardless of id gaps.
-- Change HAVING COUNT(*) >= 3 to any N.
-- Time: O(n log n)
SELECT DISTINCT num AS ConsecutiveNums
FROM (
    SELECT num,
           ROW_NUMBER() OVER (ORDER BY id)
         - ROW_NUMBER() OVER (PARTITION BY num ORDER BY id) AS island
    FROM Logs
) t
GROUP BY num, island
HAVING COUNT(*) >= 3;

/*
 * TIPS & TRICKS
 *  - "N consecutive" => self-join N times, or LAG/LEAD, or (best) gaps-and-islands with the
 *    ROW_NUMBER() difference trick.
 *  - Rows in the same run share the same (row_number overall - row_number within the value).
 *  - Always DISTINCT the output; a number can have several qualifying runs.
 *  - Related SQL problems in this list: 1193 Monthly Transactions I, 184 Department Highest Salary,
 *    178 Rank Scores (DENSE_RANK), 176 Second Highest Salary (LIMIT/OFFSET, MAX subquery),
 *    1164 Product Price at a Given Date, 262 Trips and Users, 1174 Immediate Food Delivery II,
 *    1934 Confirmation Rate.
 */
