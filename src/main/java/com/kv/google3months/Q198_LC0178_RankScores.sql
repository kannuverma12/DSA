/*
 * =====================================================================================
 * Q198 | LeetCode 178 - Rank Scores   [Medium]   (DATABASE)
 * Topics: Database, ranking, window functions
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 178 - Rank Scores)
 *   https://leetcode.com/problems/rank-scores/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Scores
 *
 *   +-------------+---------+
 *   | Column Name | Type    |
 *   +-------------+---------+
 *   | id          | int     |
 *   | score       | decimal |
 *   +-------------+---------+
 *   id is the primary key (column with unique values) for this table.
 *   Each row of this table contains the score of a game. Score is a floating point value with two decimal places.
 *
 *   Write a solution to find the rank of the scores. The ranking should be calculated according to the following rules:
 *
 *   - The scores should be ranked from the highest to the lowest.
 *   - If there is a tie between two scores, both should have the same ranking.
 *   - After a tie, the next ranking number should be the next consecutive integer value. In other words, there should be
 *     no holes between ranks.
 *
 *   Return the result table ordered by score in descending order.
 *
 *   The result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Scores table:
 *   +----+-------+
 *   | id | score |
 *   +----+-------+
 *   | 1  | 3.50  |
 *   | 2  | 3.65  |
 *   | 3  | 4.00  |
 *   | 4  | 3.85  |
 *   | 5  | 4.00  |
 *   | 6  | 3.65  |
 *   +----+-------+
 *   Output:
 *   +-------+------+
 *   | score | rank |
 *   +-------+------+
 *   | 4.00  | 1    |
 *   | 4.00  | 1    |
 *   | 3.85  | 2    |
 *   | 3.65  | 3    |
 *   | 3.65  | 3    |
 *   | 3.50  | 4    |
 *   +-------+------+
 *
 * TABLE
 *   Scores(id int PK, score decimal(3,2))
 *
 * PROBLEM
 *   Rank the scores from HIGHEST to lowest. Tied scores share the same rank, and the next rank is the NEXT INTEGER
 *   (no gaps) - i.e. DENSE ranking. Return (score, rank) ordered by score descending.
 *   Scores 3.50, 3.65, 4.00, 3.85, 4.00, 3.65  ->  4.00:1, 4.00:1, 3.85:2, 3.65:3, 3.65:3, 3.50:4
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- three ranking functions, know the difference
 *       ROW_NUMBER()  unique 1,2,3,4,5          (ties broken arbitrarily)
 *       RANK()        1,1,3,4,4,6               (ties share a rank, then a GAP)
 *       DENSE_RANK()  1,1,2,3,3,4               <- this problem
 *   Pre-window-function alternative (and the idea behind it): rank of a score = the NUMBER OF DISTINCT scores that are
 *   >= it:   (SELECT COUNT(DISTINCT s2.score) FROM Scores s2 WHERE s2.score >= s1.score).
 *
 * STEP 2: EDGE CASES
 *   - all scores equal -> every rank is 1 ; one row ; decimal comparison (use the DECIMAL type as given)
 *   - `rank` is a reserved word in newer MySQL versions: back-quote it (`rank`)
 *   - ORDER BY score DESC in the final result as the problem asks
 * =====================================================================================
 */

-- APPROACH 1 (OPTIMAL, modern): DENSE_RANK window function.
-- Time: O(n log n) for the sort
SELECT score, DENSE_RANK() OVER (ORDER BY score DESC) AS `rank`
FROM Scores
ORDER BY score DESC;

-- APPROACH 2 (works without window functions, old MySQL): count the distinct greater-or-equal scores.
-- Time: O(n^2) naive (n * distinct)
SELECT s1.score,
       (SELECT COUNT(DISTINCT s2.score) FROM Scores s2 WHERE s2.score >= s1.score) AS `rank`
FROM Scores s1
ORDER BY s1.score DESC;

-- APPROACH 3: Join against the distinct scores (rank = their position among the distinct values, descending).
SELECT s.score, COUNT(d.score) AS `rank`
FROM Scores s
JOIN (SELECT DISTINCT score FROM Scores) d ON d.score >= s.score
GROUP BY s.id, s.score
ORDER BY s.score DESC;

/*
 * TIPS & TRICKS
 *  - "Ranking WITHOUT gaps" => DENSE_RANK; "with gaps" => RANK; "unique" => ROW_NUMBER. Memorise the three.
 *  - Nth highest distinct value (176 Second Highest Salary, 177 Nth Highest Salary): DENSE_RANK() = N, or
 *    SELECT DISTINCT ... ORDER BY ... DESC LIMIT 1 OFFSET N-1 (watch NULL when the value does not exist).
 *  - Without window functions: "rank = number of distinct values >= mine".
 *  - Related: Q195 184 Department Highest Salary, 185 Department Top Three Salaries, 180 (Q123, islands), 603.
 */
