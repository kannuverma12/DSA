/*
 * =====================================================================================
 * Q252 | LeetCode 1174 - Immediate Food Delivery II   [Medium]   (DATABASE)
 * Topics: Database, "first row per group", window functions, percentages
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1174 - Immediate Food Delivery II)
 *   https://leetcode.com/problems/immediate-food-delivery-ii/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Delivery
 *
 *   +-----------------------------+---------+
 *   | Column Name                 | Type    |
 *   +-----------------------------+---------+
 *   | delivery_id                 | int     |
 *   | customer_id                 | int     |
 *   | order_date                  | date    |
 *   | customer_pref_delivery_date | date    |
 *   +-----------------------------+---------+
 *   delivery_id is the column of unique values of this table.
 *   The table holds information about food delivery to customers that make orders at some date and specify a preferred
 *   delivery date (on the same order date or after it).
 *
 *   If the customer's preferred delivery date is the same as the order date, then the order is called immediate;
 *   otherwise, it is called scheduled.
 *
 *   The first order of a customer is the order with the earliest order date that the customer made. It is guaranteed that
 *   a customer has precisely one first order.
 *
 *   Write a solution to find the percentage of immediate orders in the first orders of all customers, rounded to 2 decimal
 *   places.
 *
 *   The result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Delivery table:
 *   +-------------+-------------+------------+-----------------------------+
 *   | delivery_id | customer_id | order_date | customer_pref_delivery_date |
 *   +-------------+-------------+------------+-----------------------------+
 *   | 1           | 1           | 2019-08-01 | 2019-08-02                  |
 *   | 2           | 2           | 2019-08-02 | 2019-08-02                  |
 *   | 3           | 1           | 2019-08-11 | 2019-08-12                  |
 *   | 4           | 3           | 2019-08-24 | 2019-08-24                  |
 *   | 5           | 3           | 2019-08-21 | 2019-08-22                  |
 *   | 6           | 2           | 2019-08-11 | 2019-08-13                  |
 *   | 7           | 4           | 2019-08-09 | 2019-08-09                  |
 *   +-------------+-------------+------------+-----------------------------+
 *   Output:
 *   +----------------------+
 *   | immediate_percentage |
 *   +----------------------+
 *   | 50.00                |
 *   +----------------------+
 *   Explanation:
 *   The customer id 1 has a first order with delivery id 1 and it is scheduled.
 *   The customer id 2 has a first order with delivery id 2 and it is immediate.
 *   The customer id 3 has a first order with delivery id 5 and it is scheduled.
 *   The customer id 4 has a first order with delivery id 7 and it is immediate.
 *   Hence, half the customers have immediate first orders.
 *
 * TABLE
 *   Delivery(delivery_id int PK, customer_id int, order_date date, customer_pref_delivery_date date)
 *   An order is IMMEDIATE if order_date = customer_pref_delivery_date, otherwise SCHEDULED. Every customer's FIRST order is the one
 *   with the earliest order_date (it is unique per customer).
 *
 * PROBLEM
 *   Report the PERCENTAGE of immediate orders among the customers' FIRST orders, rounded to 2 decimals (column immediate_percentage).
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- "first row per group" + a percentage by conditional AVG
 *   (1) Identify each customer's first order: join with MIN(order_date) per customer, or ROW_NUMBER() OVER (PARTITION BY customer_id
 *       ORDER BY order_date) = 1, or a (customer_id, order_date) IN (SELECT customer_id, MIN(order_date) ...) filter.
 *   (2) Over those rows, percentage = 100 * AVG(order_date = customer_pref_delivery_date)  (AVG of a 0/1 value is the fraction).
 *
 * STEP 2: EDGE CASES
 *   - customers with several orders: ONLY the earliest counts
 *   - round AFTER multiplying by 100 ; ensure decimal arithmetic (AVG gives a decimal, COUNT/COUNT would not in some dialects)
 *   - a customer's earliest date is unique, so no tie handling is needed
 * =====================================================================================
 */

-- APPROACH 1: row-value IN a per-customer MIN(order_date) subquery.
-- Time: O(n)
SELECT ROUND(100 * AVG(order_date = customer_pref_delivery_date), 2) AS immediate_percentage
FROM Delivery
WHERE (customer_id, order_date) IN (SELECT customer_id, MIN(order_date) FROM Delivery GROUP BY customer_id);

-- APPROACH 2: window function - ROW_NUMBER marks the first order of each customer.
SELECT ROUND(100 * AVG(order_date = customer_pref_delivery_date), 2) AS immediate_percentage
FROM (
    SELECT order_date, customer_pref_delivery_date,
           ROW_NUMBER() OVER (PARTITION BY customer_id ORDER BY order_date) AS rn
    FROM Delivery
) first_orders
WHERE rn = 1;

-- APPROACH 3: explicit conditional counts over a join with the per-customer minimum.
SELECT ROUND(100 * SUM(CASE WHEN d.order_date = d.customer_pref_delivery_date THEN 1 ELSE 0 END) / COUNT(*), 2) AS immediate_percentage
FROM Delivery d
JOIN (SELECT customer_id, MIN(order_date) AS first_date FROM Delivery GROUP BY customer_id) f
  ON f.customer_id = d.customer_id AND f.first_date = d.order_date;

/*
 * TIPS & TRICKS
 *  - "First/latest row per entity" => MIN/MAX(date) join, `(key, date) IN (SELECT key, MIN(date) ... GROUP BY key)`, or
 *    ROW_NUMBER() ... = 1. Pick whichever your dialect supports.
 *  - A percentage of a condition = 100 * AVG(condition) (condition evaluates to 1/0).
 *  - Order of operations in ROUND(100 * AVG(...), 2): scale first, round last.
 *  - Related: Q244 1164 (latest row as of a date), Q195 184, Q249 262, Q257 1934, 550 Game Play Analysis IV, 1045.
 */
