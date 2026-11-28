/*
 * =====================================================================================
 * Q248 | LeetCode 176 - Second Highest Salary   [Medium]   (DATABASE)
 * Topics: Database, ranking, subqueries, NULL handling
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 176 - Second Highest Salary)
 *   https://leetcode.com/problems/second-highest-salary/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Employee
 *
 *   +-------------+------+
 *   | Column Name | Type |
 *   +-------------+------+
 *   | id          | int  |
 *   | salary      | int  |
 *   +-------------+------+
 *   id is the primary key (column with unique values) for this table.
 *   Each row of this table contains information about the salary of an employee.
 *
 *   Write a solution to find the second highest distinct salary from the Employee table. If there is no second highest
 *   salary, return null (return None in Pandas).
 *
 *   The result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Employee table:
 *   +----+--------+
 *   | id | salary |
 *   +----+--------+
 *   | 1  | 100    |
 *   | 2  | 200    |
 *   | 3  | 300    |
 *   +----+--------+
 *   Output:
 *   +---------------------+
 *   | SecondHighestSalary |
 *   +---------------------+
 *   | 200                 |
 *   +---------------------+
 *
 *   Example 2:
 *
 *   Input:
 *   Employee table:
 *   +----+--------+
 *   | id | salary |
 *   +----+--------+
 *   | 1  | 100    |
 *   +----+--------+
 *   Output:
 *   +---------------------+
 *   | SecondHighestSalary |
 *   +---------------------+
 *   | null                |
 *   +---------------------+
 *
 * TABLE
 *   Employee(id int PK, salary int)
 *
 * PROBLEM
 *   Report the SECOND HIGHEST DISTINCT salary as a column named SecondHighestSalary; if there is no second highest return NULL
 *   (the result must still contain ONE row).
 *   salaries 100, 200, 300 -> 200      salaries 100 (only one distinct value) -> NULL
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- "N-th distinct value" => DISTINCT + ORDER BY ... DESC + LIMIT/OFFSET, or MAX below the MAX, or
 *   DENSE_RANK() = 2.
 *     (a) MAX of the salaries strictly below the overall MAX (works everywhere, and returns NULL naturally when none exists)
 *     (b) SELECT DISTINCT ... ORDER BY salary DESC LIMIT 1 OFFSET 1 - but it returns NO ROW when there is no second salary, so
 *         it must be WRAPPED in an outer SELECT (a scalar subquery) to turn "no row" into NULL
 *     (c) DENSE_RANK() OVER (ORDER BY salary DESC) = 2 (generalises to the N-th highest, LC 177)
 *
 * STEP 2: EDGE CASES
 *   - duplicates of the maximum ("300, 300, 200" -> 200, not 300) - the reason for DISTINCT / strict "<"
 *   - a single row or all equal salaries -> NULL (one row with NULL, not an empty result)
 *   - NULL salaries are ignored by MAX and ORDER BY handling differs by dialect
 * =====================================================================================
 */

-- APPROACH 1 (portable, shortest): MAX of everything below the MAX.
-- Time: O(n)   (two scans / one scan with an index)
SELECT MAX(salary) AS SecondHighestSalary
FROM Employee
WHERE salary < (SELECT MAX(salary) FROM Employee);

-- APPROACH 2: DISTINCT + ORDER BY + OFFSET, wrapped so that a missing value becomes NULL.
-- Time: O(n log n) for the sort
SELECT (SELECT DISTINCT salary
        FROM Employee
        ORDER BY salary DESC
        LIMIT 1 OFFSET 1) AS SecondHighestSalary;

-- APPROACH 3: DENSE_RANK window function (ties share a rank) - change `= 2` to `= N` for the N-th highest.
SELECT (SELECT MAX(salary)
        FROM (SELECT salary, DENSE_RANK() OVER (ORDER BY salary DESC) AS rnk FROM Employee) ranked
        WHERE rnk = 2) AS SecondHighestSalary;

/*
 * TIPS & TRICKS
 *  - "Must return NULL (one row) when it does not exist" => aggregate (MAX) or wrap a LIMIT/OFFSET query in a scalar subquery.
 *  - Distinct ranking: DENSE_RANK; position among ALL rows: ROW_NUMBER; ties with gaps: RANK (see Q198 178).
 *  - N-th highest: LIMIT 1 OFFSET N-1 on DISTINCT values, or DENSE_RANK() = N.
 *  - Related: Q195 184 Department Highest Salary, 177 Nth Highest Salary, 185 Department Top Three Salaries, Q198 178.
 */
