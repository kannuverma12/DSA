/*
 * =====================================================================================
 * Q249 | LeetCode 262 - Trips and Users   [Hard]   (DATABASE)
 * Topics: Database, JOIN, filtering, conditional aggregation, ratios
 * =====================================================================================
 *
 * TABLES
 *   Trips(id, client_id, driver_id, city_id, status enum('completed','cancelled_by_driver','cancelled_by_client'), request_at date)
 *   Users(users_id, banned enum('Yes','No'), role enum('client','driver','partner'))
 *   client_id and driver_id both reference Users.users_id.
 *
 * OFFICIAL STATEMENT  (LeetCode 262 - Trips and Users)
 *   https://leetcode.com/problems/trips-and-users/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Trips
 *
 *   +-------------+----------+
 *   | Column Name | Type     |
 *   +-------------+----------+
 *   | id          | int      |
 *   | client_id   | int      |
 *   | driver_id   | int      |
 *   | city_id     | int      |
 *   | status      | enum     |
 *   | request_at  | varchar  |
 *   +-------------+----------+
 *   id is the primary key (column with unique values) for this table.
 *   The table holds all taxi trips. Each trip has a unique id, while client_id and driver_id are foreign keys to the
 *   users_id at the Users table.
 *   Status is an ENUM (category) type of ('completed', 'cancelled_by_driver', 'cancelled_by_client').
 *
 *   Table: Users
 *
 *   +-------------+----------+
 *   | Column Name | Type     |
 *   +-------------+----------+
 *   | users_id    | int      |
 *   | banned      | enum     |
 *   | role        | enum     |
 *   +-------------+----------+
 *   users_id is the primary key (column with unique values) for this table.
 *   The table holds all users. Each user has a unique users_id, and role is an ENUM type of ('client', 'driver',
 *   'partner').
 *   banned is an ENUM (category) type of ('Yes', 'No').
 *
 *   The cancellation rate is computed by dividing the number of canceled (by client or driver) requests with unbanned
 *   users by the total number of requests with unbanned users on that day.
 *
 *   Write a solution to find the cancellation rate of requests with unbanned users (both client and driver must not be
 *   banned) each day between "2013-10-01" and "2013-10-03" with at least one trip. Round Cancellation Rate to two decimal
 *   points.
 *
 *   Return the result table in any order.
 *
 *   The result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Trips table:
 *   +----+-----------+-----------+---------+---------------------+------------+
 *   | id | client_id | driver_id | city_id | status              | request_at |
 *   +----+-----------+-----------+---------+---------------------+------------+
 *   | 1  | 1         | 10        | 1       | completed           | 2013-10-01 |
 *   | 2  | 2         | 11        | 1       | cancelled_by_driver | 2013-10-01 |
 *   | 3  | 3         | 12        | 6       | completed           | 2013-10-01 |
 *   | 4  | 4         | 13        | 6       | cancelled_by_client | 2013-10-01 |
 *   | 5  | 1         | 10        | 1       | completed           | 2013-10-02 |
 *   | 6  | 2         | 11        | 6       | completed           | 2013-10-02 |
 *   | 7  | 3         | 12        | 6       | completed           | 2013-10-02 |
 *   | 8  | 2         | 12        | 12      | completed           | 2013-10-03 |
 *   | 9  | 3         | 10        | 12      | completed           | 2013-10-03 |
 *   | 10 | 4         | 13        | 12      | cancelled_by_driver | 2013-10-03 |
 *   +----+-----------+-----------+---------+---------------------+------------+
 *   Users table:
 *   +----------+--------+--------+
 *   | users_id | banned | role   |
 *   +----------+--------+--------+
 *   | 1        | No     | client |
 *   | 2        | Yes    | client |
 *   | 3        | No     | client |
 *   | 4        | No     | client |
 *   | 10       | No     | driver |
 *   | 11       | No     | driver |
 *   | 12       | No     | driver |
 *   | 13       | No     | driver |
 *   +----------+--------+--------+
 *   Output:
 *   +------------+-------------------+
 *   | Day        | Cancellation Rate |
 *   +------------+-------------------+
 *   | 2013-10-01 | 0.33              |
 *   | 2013-10-02 | 0.00              |
 *   | 2013-10-03 | 0.50              |
 *   +------------+-------------------+
 *   Explanation:
 *   On 2013-10-01:
 *     - There were 4 requests in total, 2 of which were canceled.
 *     - However, the request with Id=2 was made by a banned client (User_Id=2), so it is ignored in the calculation.
 *     - Hence there are 3 unbanned requests in total, 1 of which was canceled.
 *     - The Cancellation Rate is (1 / 3) = 0.33
 *   On 2013-10-02:
 *     - There were 3 requests in total, 0 of which were canceled.
 *     - The request with Id=6 was made by a banned client, so it is ignored.
 *     - Hence there are 2 unbanned requests in total, 0 of which were canceled.
 *     - The Cancellation Rate is (0 / 2) = 0.00
 *   On 2013-10-03:
 *     - There were 3 requests in total, 1 of which was canceled.
 *     - The request with Id=8 was made by a banned client, so it is ignored.
 *     - Hence there are 2 unbanned request in total, 1 of which were canceled.
 *     - The Cancellation Rate is (1 / 2) = 0.50
 *
 * PROBLEM
 *   For every day between 2013-10-01 and 2013-10-03 (inclusive) report the CANCELLATION RATE =
 *        (number of cancelled trips, by driver or client) / (total number of trips)
 *   counting ONLY trips where BOTH the client AND the driver are NOT banned. Round to two decimals. Columns: Day, Cancellation Rate.
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- "filter through joins, then a RATIO by conditional aggregation"
 *   (1) Join Trips to Users TWICE (alias c for the client, d for the driver) and keep rows with c.banned = 'No' AND d.banned = 'No'.
 *   (2) Restrict request_at to the date range.
 *   (3) GROUP BY day and compute  SUM(status <> 'completed') / COUNT(*)   (MySQL boolean sum) or
 *       AVG(status <> 'completed')  or  SUM(CASE WHEN status LIKE 'cancelled%' THEN 1 ELSE 0 END) * 1.0 / COUNT(*).
 *   AVG of a 0/1 expression is exactly the ratio - a neat shortcut.
 *
 * STEP 2: EDGE CASES
 *   - a day whose trips are all by banned users does not appear at all (the join removes them) - the problem accepts that
 *   - integer division: make one operand a decimal (1.0 *, or use AVG) - otherwise 1/3 becomes 0
 *   - banned drivers matter as much as banned clients (join both roles)
 *   - ROUND(x, 2) formatting; column names with spaces need quotes/backticks
 * =====================================================================================
 */

-- APPROACH 1 (readable): two joins, conditional sum / count.
-- Time: O(T) with hash joins on the primary keys
SELECT t.request_at AS Day,
       ROUND(SUM(CASE WHEN t.status <> 'completed' THEN 1 ELSE 0 END) / COUNT(*), 2) AS `Cancellation Rate`
FROM Trips t
JOIN Users c ON c.users_id = t.client_id AND c.banned = 'No'
JOIN Users d ON d.users_id = t.driver_id AND d.banned = 'No'
WHERE t.request_at BETWEEN '2013-10-01' AND '2013-10-03'
GROUP BY t.request_at;

-- APPROACH 2 (shortest): AVG of a boolean = ratio.
SELECT t.request_at AS Day,
       ROUND(AVG(t.status <> 'completed'), 2) AS `Cancellation Rate`
FROM Trips t
WHERE t.request_at BETWEEN '2013-10-01' AND '2013-10-03'
  AND t.client_id IN (SELECT users_id FROM Users WHERE banned = 'No')
  AND t.driver_id IN (SELECT users_id FROM Users WHERE banned = 'No')
GROUP BY t.request_at;

-- APPROACH 3: Pre-filter the unbanned users in a CTE, then reuse it for both roles.
WITH ok AS (SELECT users_id FROM Users WHERE banned = 'No')
SELECT t.request_at AS Day,
       ROUND(SUM(t.status LIKE 'cancelled%') / COUNT(*), 2) AS `Cancellation Rate`
FROM Trips t
JOIN ok c ON c.users_id = t.client_id
JOIN ok d ON d.users_id = t.driver_id
WHERE t.request_at BETWEEN '2013-10-01' AND '2013-10-03'
GROUP BY t.request_at;

/*
 * TIPS & TRICKS
 *  - Ratios per group: conditional SUM / COUNT, or AVG(boolean expression). Beware of integer division.
 *  - A table that references another table through TWO foreign keys (client, driver) needs TWO joins with different aliases.
 *  - Filter early (unbanned users, date range) so the aggregate only sees valid rows.
 *  - Related: Q191 1193 (same conditional aggregation), Q257 1934 Confirmation Rate (ratio with a LEFT JOIN for users without
 *    rows), Q252 1174, 1141 User Activity for the Past 30 Days, 1633 Percentage of Users Attended a Contest.
 */
