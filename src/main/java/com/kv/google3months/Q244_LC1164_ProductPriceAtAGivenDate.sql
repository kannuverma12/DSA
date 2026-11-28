/*
 * =====================================================================================
 * Q244 | LeetCode 1164 - Product Price at a Given Date   [Medium]   (DATABASE)
 * Topics: Database, "latest row <= a date", window functions, correlated subquery, UNION
 * =====================================================================================
 *
 * OFFICIAL STATEMENT  (LeetCode 1164 - Product Price at a Given Date)
 *   https://leetcode.com/problems/product-price-at-a-given-date/description/?envType=company&envId=google&favoriteSlug=google-three-months
 *
 *   Table: Products
 *
 *   +---------------+---------+
 *   | Column Name   | Type    |
 *   +---------------+---------+
 *   | product_id    | int     |
 *   | new_price     | int     |
 *   | change_date   | date    |
 *   +---------------+---------+
 *   (product_id, change_date) is the primary key (combination of columns with unique values) of this table.
 *   Each row of this table indicates that the price of some product was changed to a new price at some date.
 *
 *   Initially, all products have price 10.
 *
 *   Write a solution to find the prices of all products on the date 2019-08-16.
 *
 *   Return the result table in any order.
 *
 *   The result format is in the following example.
 *
 *   Example 1:
 *
 *   Input:
 *   Products table:
 *   +------------+-----------+-------------+
 *   | product_id | new_price | change_date |
 *   +------------+-----------+-------------+
 *   | 1          | 20        | 2019-08-14  |
 *   | 2          | 50        | 2019-08-14  |
 *   | 1          | 30        | 2019-08-15  |
 *   | 1          | 35        | 2019-08-16  |
 *   | 2          | 65        | 2019-08-17  |
 *   | 3          | 20        | 2019-08-18  |
 *   +------------+-----------+-------------+
 *   Output:
 *   +------------+-------+
 *   | product_id | price |
 *   +------------+-------+
 *   | 2          | 50    |
 *   | 1          | 35    |
 *   | 3          | 10    |
 *   +------------+-------+
 *
 * TABLE
 *   Products(product_id int, new_price int, change_date date)   PK = (product_id, change_date)
 *   Every row says: from `change_date` on, the product costs `new_price`. Before its first change a product costs 10.
 *
 * PROBLEM
 *   Return the price of EVERY product on 2019-08-16 (columns product_id, price).
 *
 * -------------------------------------------------------------------------------------
 * STEP 1: RECOGNISE THE PATTERN  -- "the most recent record AS OF a date" (a temporal / point-in-time lookup)
 *   For each product we need the row with the LARGEST change_date that is <= '2019-08-16'. Products that have no such row
 *   (all their changes happen later) fall back to the default price 10. Typical building blocks:
 *     (a) correlated subquery  /  JOIN to MAX(change_date) per product  /  ROW_NUMBER() OVER (PARTITION BY product_id ORDER BY
 *         change_date DESC) = 1 on the rows filtered by the date
 *     (b) UNION ALL of two disjoint sets: products WITH a price on/before the date, and products WITHOUT one (price 10)
 *     (c) LEFT JOIN from the list of all products so the default can be produced with COALESCE
 *
 * STEP 2: EDGE CASES
 *   - a product whose FIRST change is after the date -> default 10 (must still appear in the output!)
 *   - several changes before the date -> only the latest one counts ; a change exactly ON the date counts (<=)
 *   - products appear only through their change rows, so derive the product list with SELECT DISTINCT product_id
 * =====================================================================================
 */

-- APPROACH 1 (clear): all products LEFT JOINed to their latest price on or before the date; COALESCE gives the default.
-- Time: O(n) with an index on (product_id, change_date)
SELECT p.product_id,
       COALESCE(latest.new_price, 10) AS price
FROM (SELECT DISTINCT product_id FROM Products) p
LEFT JOIN (
    SELECT x.product_id, x.new_price
    FROM Products x
    JOIN (SELECT product_id, MAX(change_date) AS d
          FROM Products
          WHERE change_date <= '2019-08-16'
          GROUP BY product_id) m
      ON m.product_id = x.product_id AND m.d = x.change_date
) latest ON latest.product_id = p.product_id;

-- APPROACH 2: UNION ALL - products priced by the date, plus the remaining products at the default 10.
SELECT product_id, new_price AS price
FROM Products
WHERE (product_id, change_date) IN (SELECT product_id, MAX(change_date) FROM Products WHERE change_date <= '2019-08-16' GROUP BY product_id)
UNION ALL
SELECT product_id, 10 AS price
FROM Products
GROUP BY product_id
HAVING MIN(change_date) > '2019-08-16';

-- APPROACH 3 (window function): rank the rows of each product by date descending among the eligible rows.
SELECT p.product_id, COALESCE(r.new_price, 10) AS price
FROM (SELECT DISTINCT product_id FROM Products) p
LEFT JOIN (
    SELECT product_id, new_price,
           ROW_NUMBER() OVER (PARTITION BY product_id ORDER BY change_date DESC) AS rn
    FROM Products
    WHERE change_date <= '2019-08-16'
) r ON r.product_id = p.product_id AND r.rn = 1;

/*
 * TIPS & TRICKS
 *  - "Value as of a date" => filter rows with date <= D, then take the LAST per key (MAX(date) join, or ROW_NUMBER = 1).
 *  - Keys that vanish after filtering must come back through a LEFT JOIN from the full key list (or a UNION ALL branch).
 *  - COALESCE(x, default) supplies the default for missing rows.
 *  - Related SQL here: Q123 180, Q191 1193, Q195 184, Q198 178, Q248 176, Q249 262, Q252 1174, Q257 1934; the algorithmic cousin
 *    is Q145 981 (Time Based Key-Value Store: floor lookup by timestamp).
 */
