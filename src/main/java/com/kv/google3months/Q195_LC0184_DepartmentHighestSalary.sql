/*
 * =====================================================================================
 * Q195 | LeetCode 184 - Department Highest Salary   [Medium]   (DATABASE)
 * Topics: Database, JOIN, subquery, window functions
 * =====================================================================================
 *
 * TABLES
 *   Employee(id int PK, name varchar, salary int, departmentId int)
 *   Department(id int PK, name varchar)
 *
 * OFFICIAL STATEMENT  (LeetCode 184 - Department Highest Salary)
 *   https://leetcode.com/problems/department-highest-salary/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Employee
 *
 *   +--------------+---------+
 *   | Column Name  | Type    |
 *   +--------------+---------+
 *   | id           | int     |
 *   | name         | varchar |
 *   | salary       | int     |
 *   | departmentId | int     |
 *   +--------------+---------+
 *   id is the primary key (column with unique values) for this table.
 *   departmentId is a foreign key (reference columns) of the ID from the Department table.
 *   Each row of this table indicates the ID, name, and salary of an employee. It also contains the ID of their department.
 *
 *   Table: Department
 *
 *   +-------------+---------+
 *   | Column Name | Type    |
 *   +-------------+---------+
 *   | id          | int     |
 *   | name        | varchar |
 *   +-------------+---------+
 *   id is the primary key (column with unique values) for this table. It is guaranteed that department name is not NULL.
 *   Each row of this table indicates the ID of a department and its name.
 *
 *   Write a solution to find employees who have the highest salary in each of the departments.
 *
 *   Return the result table in any order.
 *
 *   The result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Employee table:
 *   +----+-------+--------+--------------+
 *   | id | name  | salary | departmentId |
 *   +----+-------+--------+--------------+
 *   | 1  | Joe   | 70000  | 1            |
 *   | 2  | Jim   | 90000  | 1            |
 *   | 3  | Henry | 80000  | 2            |
 *   | 4  | Sam   | 60000  | 2            |
 *   | 5  | Max   | 90000  | 1            |
 *   +----+-------+--------+--------------+
 *   Department table:
 *   +----+-------+
 *   | id | name  |
 *   +----+-------+
 *   | 1  | IT    |
 *   | 2  | Sales |
 *   +----+-------+
 *   Output:
 *   +------------+----------+--------+
 *   | Department | Employee | Salary |
 *   +------------+----------+--------+
 *   | IT         | Jim      | 90000  |
 *   | Sales      | Henry    | 80000  |
 *   | IT         | Max      | 90000  |
 *   +------------+----------+--------+
 *   Explanation: Max and Jim both have the highest salary in the IT department and Henry has the highest salary in the
 *   Sales department.
 *
 * PROBLEM
 *   For EACH department list the employees with the HIGHEST salary in that department (ties: list all of them).
 *   Output columns: Department (department name), Employee (employee name), Salary.
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- "per-group maximum, then the rows that attain it"  (greatest-n-per-group, n = 1)
 *   Three standard shapes:
 *     (a) JOIN with a per-department MAX subquery (compare (departmentId, salary) pairs)
 *     (b) correlated subquery: salary = (SELECT MAX(...) FROM Employee WHERE departmentId = e.departmentId)
 *     (c) WINDOW FUNCTION: RANK()/DENSE_RANK() OVER (PARTITION BY departmentId ORDER BY salary DESC) = 1
 *         (or MAX(salary) OVER (PARTITION BY departmentId) = salary)
 *   Ties MUST all be returned, so use RANK / DENSE_RANK (never ROW_NUMBER) or a MAX comparison.
 *
 * STEP 2: EDGE CASES
 *   - several employees with the same top salary -> all of them
 *   - a department with no employees -> not in the output (use an INNER JOIN)
 *   - employees with NULL departmentId are excluded by the join
 *   - join Department to get the NAME and alias the output columns exactly
 * =====================================================================================
 */

-- APPROACH 1: Compare (departmentId, salary) with the per-department maximum (IN with a row value).
-- Time: O(n) with a hash aggregate + join
SELECT d.name AS Department, e.name AS Employee, e.salary AS Salary
FROM Employee e
JOIN Department d ON d.id = e.departmentId
WHERE (e.departmentId, e.salary) IN (SELECT departmentId, MAX(salary) FROM Employee GROUP BY departmentId);

-- APPROACH 2: Join with the grouped maxima (works in every dialect).
SELECT d.name AS Department, e.name AS Employee, e.salary AS Salary
FROM Employee e
JOIN (SELECT departmentId, MAX(salary) AS maxSalary FROM Employee GROUP BY departmentId) m
  ON m.departmentId = e.departmentId AND m.maxSalary = e.salary
JOIN Department d ON d.id = e.departmentId;

-- APPROACH 3: Correlated subquery (simple to read, can be slower on large tables).
SELECT d.name AS Department, e.name AS Employee, e.salary AS Salary
FROM Employee e
JOIN Department d ON d.id = e.departmentId
WHERE e.salary = (SELECT MAX(e2.salary) FROM Employee e2 WHERE e2.departmentId = e.departmentId);

-- APPROACH 4 (OPTIMAL, modern): window function - one scan, ties kept by RANK/DENSE_RANK.
SELECT Department, Employee, Salary
FROM (
    SELECT d.name AS Department, e.name AS Employee, e.salary AS Salary,
           DENSE_RANK() OVER (PARTITION BY e.departmentId ORDER BY e.salary DESC) AS rnk
    FROM Employee e
    JOIN Department d ON d.id = e.departmentId
) ranked
WHERE rnk = 1;

/*
 * TIPS & TRICKS
 *  - "Top 1 per group" => MAX in a grouped subquery joined back, or RANK() OVER (PARTITION BY ... ORDER BY ... DESC) = 1.
 *  - Ties: RANK / DENSE_RANK keep all tied rows; ROW_NUMBER would arbitrarily drop all but one.
 *  - Top N per group (e.g. "top 3 distinct salaries", LC 185 Department Top Three Salaries) => DENSE_RANK() <= 3.
 *  - Related: Q198 178 Rank Scores, 176 Second Highest Salary (LIMIT/OFFSET or MAX of values below the MAX),
 *    185, 1076 Project Employees II, 1321 Restaurant Growth, 550 Game Play Analysis IV.
 */
