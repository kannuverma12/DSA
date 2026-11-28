/*
 * =====================================================================================
 * Q191 | LeetCode 1193 - Monthly Transactions I   [Medium]   (DATABASE)
 * Topics: Database, GROUP BY, conditional aggregation
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1193 - Monthly Transactions I)
 *   https://leetcode.com/problems/monthly-transactions-i/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Transactions
 *
 *   +---------------+---------+
 *   | Column Name   | Type    |
 *   +---------------+---------+
 *   | id            | int     |
 *   | country       | varchar |
 *   | state         | enum    |
 *   | amount        | int     |
 *   | trans_date    | date    |
 *   +---------------+---------+
 *   id is the primary key of this table.
 *   The table has information about incoming transactions.
 *   The state column is an enum of type ["approved", "declined"].
 *
 *   Write an SQL query to find for each month and country, the number of transactions and their total amount, the number
 *   of approved transactions and their total amount.
 *
 *   Return the result table in any order.
 *
 *   The query result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Transactions table:
 *   +------+---------+----------+--------+------------+
 *   | id   | country | state    | amount | trans_date |
 *   +------+---------+----------+--------+------------+
 *   | 121  | US      | approved | 1000   | 2018-12-18 |
 *   | 122  | US      | declined | 2000   | 2018-12-19 |
 *   | 123  | US      | approved | 2000   | 2019-01-01 |
 *   | 124  | DE      | approved | 2000   | 2019-01-07 |
 *   +------+---------+----------+--------+------------+
 *   Output:
 *   +----------+---------+-------------+----------------+--------------------+-----------------------+
 *   | month    | country | trans_count | approved_count | trans_total_amount | approved_total_amount |
 *   +----------+---------+-------------+----------------+--------------------+-----------------------+
 *   | 2018-12  | US      | 2           | 1              | 3000               | 1000                  |
 *   | 2019-01  | US      | 1           | 1              | 2000               | 2000                  |
 *   | 2019-01  | DE      | 1           | 1              | 2000               | 2000                  |
 *   +----------+---------+-------------+----------------+--------------------+-----------------------+
 *
 * TABLE
 *   Transactions(id int PK, country varchar, state enum('approved','declined'), amount int, trans_date date)
 *
 * PROBLEM
 *   For every MONTH and COUNTRY report: the number of transactions and their total amount, and the number of APPROVED
 *   transactions and their total amount. Month is formatted 'YYYY-MM'. Return in any order.
 *
 *   Example output row:  month '2018-12' | country 'US' | trans_count 2 | approved_count 1 |
 *                        trans_total_amount 3000 | approved_total_amount 1000
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- GROUP BY + CONDITIONAL AGGREGATION
 *   "Several different counts/sums over the same groups" => ONE GROUP BY and aggregate functions whose argument is a
 *   CASE expression (or a boolean/IF used inside SUM/COUNT):
 *       COUNT(*)                                   all rows of the group
 *       SUM(state = 'approved')                    MySQL: boolean is 0/1, so SUM counts matches
 *       SUM(CASE WHEN state='approved' THEN amount ELSE 0 END)     portable form
 *   The month key is a string prefix of the date: DATE_FORMAT(trans_date,'%Y-%m') (MySQL) or LEFT(trans_date, 7).
 *
 * STEP 2: EDGE CASES
 *   - a month/country with NO approved rows: the approved sum must be 0, not NULL (CASE ... ELSE 0 / COALESCE)
 *   - countries may be NULL in some variants (GROUP BY puts NULLs together)
 *   - use the same month expression in SELECT and GROUP BY
 *   - COUNT(CASE WHEN ... THEN 1 END) skips NULLs; COUNT(*) does not
 * =====================================================================================
 */

-- APPROACH 1 (MySQL idiom): boolean sums.
-- Time: O(n) with a hash/sort aggregate
SELECT DATE_FORMAT(trans_date, '%Y-%m')                                  AS month,
       country,
       COUNT(*)                                                           AS trans_count,
       SUM(state = 'approved')                                            AS approved_count,
       SUM(amount)                                                        AS trans_total_amount,
       SUM(CASE WHEN state = 'approved' THEN amount ELSE 0 END)           AS approved_total_amount
FROM Transactions
GROUP BY DATE_FORMAT(trans_date, '%Y-%m'), country;

-- APPROACH 2 (portable SQL): CASE inside COUNT/SUM, LEFT() for the month (works in MySQL, with minor changes elsewhere).
SELECT LEFT(trans_date, 7)                                                AS month,
       country,
       COUNT(*)                                                           AS trans_count,
       COUNT(CASE WHEN state = 'approved' THEN 1 END)                     AS approved_count,
       SUM(amount)                                                        AS trans_total_amount,
       COALESCE(SUM(CASE WHEN state = 'approved' THEN amount END), 0)     AS approved_total_amount
FROM Transactions
GROUP BY LEFT(trans_date, 7), country;

-- APPROACH 3 (two aggregates joined) - shown only to explain why it is unnecessary: you would compute totals and approved
-- totals in two subqueries and LEFT JOIN them on (month, country), which scans the table twice.
SELECT t.month, t.country, t.trans_count, COALESCE(a.approved_count, 0) AS approved_count,
       t.trans_total_amount, COALESCE(a.approved_total_amount, 0) AS approved_total_amount
FROM (SELECT LEFT(trans_date, 7) AS month, country, COUNT(*) AS trans_count, SUM(amount) AS trans_total_amount
      FROM Transactions GROUP BY LEFT(trans_date, 7), country) t
LEFT JOIN (SELECT LEFT(trans_date, 7) AS month, country, COUNT(*) AS approved_count, SUM(amount) AS approved_total_amount
           FROM Transactions WHERE state = 'approved' GROUP BY LEFT(trans_date, 7), country) a
       ON a.month = t.month AND a.country <=> t.country;                 -- <=> is the NULL-safe equality in MySQL

/*
 * TIPS & TRICKS
 *  - Multiple metrics per group => ONE pass with conditional aggregation (SUM(CASE WHEN ...)) instead of several
 *    self-joins. This is the most reusable SQL idiom for report-style questions.
 *  - Pivot-like outputs (counts per category as columns) use the same trick.
 *  - Remember the ELSE 0 / COALESCE for empty groups; NULL sums break downstream arithmetic.
 *  - Related problems in this list: Q123 180 Consecutive Numbers, Q195 184 Department Highest Salary, Q198 178 Rank
 *    Scores, 176 Second Highest Salary, 262 Trips and Users (ratio via conditional counts), 1174, 1934 Confirmation
 *    Rate, 1164.
 */
