# 📊 Generate SQL - Example Prompts

## 🎯 How to Use the SQL Generator

Open **http://localhost:8081/frontend.html** and go to the **"📊 Generate SQL"** section.

---

## ✨ Example Prompts You Can Try

### **Basic Queries**

#### 1. Simple SELECT
```
Get all users who signed up in 2025
```

#### 2. Filtering by Date Range
```
Find all orders placed between January 1, 2025 and March 31, 2025
```

#### 3. Search Pattern
```
Get all products whose name contains 'laptop'
```

#### 4. Count Records
```
Count how many active customers we have
```

---

### **Intermediate Queries**

#### 5. JOIN Operations
```
Get all orders with customer names and email addresses
```

#### 6. GROUP BY and Aggregation
```
Show total sales amount for each product category
```

#### 7. Sorting
```
List top 10 highest-paid employees sorted by salary
```

#### 8. Multiple Conditions
```
Find all premium users who have made more than 5 purchases and joined after 2024
```

---

### **Advanced Queries**

#### 9. Subqueries
```
Find all customers who have spent more than the average customer spending
```

#### 10. Complex JOIN
```
Get all products that have never been ordered
```

#### 11. Date Calculations
```
Find all subscriptions that expire in the next 30 days
```

#### 12. Nested Aggregation
```
Show departments with average salary above company average
```

---

### **Data Modification**

#### 13. INSERT
```
Create a query to insert a new user with username 'john_doe', email 'john@example.com', and signup date today
```

#### 14. UPDATE
```
Update all inactive users to set their status to 'archived' if they haven't logged in for 365 days
```

#### 15. DELETE
```
Delete all temporary records older than 90 days
```

---

### **Analytics & Reporting**

#### 16. Sales Reports
```
Generate monthly sales report showing total revenue, number of orders, and average order value for 2025
```

#### 17. User Activity
```
Find the 5 most active users based on number of logins in the last 30 days
```

#### 18. Growth Metrics
```
Show new user signups by month for the year 2025
```

#### 19. Inventory
```
List all products with stock quantity below 10 units
```

---

### **Database Administration**

#### 20. Find Duplicates
```
Find duplicate email addresses in the users table
```

#### 21. Data Validation
```
Find all records where email is null or empty
```

#### 22. Schema Analysis
```
Get total count of records in each table in the database
```

---

## 💡 Tips for Best Results

### **Be Specific**
✅ **Good:** "Get all users who signed up in 2025"
❌ **Bad:** "Get users"

### **Include Details**
✅ **Good:** "Find orders placed between Jan 1 and Dec 31, 2025 with status 'completed'"
❌ **Bad:** "Find some orders"

### **Specify Table Names (if known)**
✅ **Good:** "Get all records from the customers table where country is 'USA'"
❌ **Bad:** "Get USA data"

### **Mention Relationships**
✅ **Good:** "Get all orders with customer names from the users table"
❌ **Bad:** "Get orders and customers"

### **Include Sort/Limit Requirements**
✅ **Good:** "Show top 10 products by sales, sorted by revenue descending"
❌ **Bad:** "Show products"

---

## 🎨 Prompt Templates

### **Template 1: Basic Query**
```
Get [what you want] from [table name] where [condition]
```

**Example:**
```
Get all products from inventory where price is less than 100
```

---

### **Template 2: Joined Query**
```
Get [columns] from [table1] joined with [table2] where [condition]
```

**Example:**
```
Get order ID, customer name, and total amount from orders joined with customers where order date is in 2025
```

---

### **Template 3: Aggregation Query**
```
Show [aggregation function] of [column] grouped by [column] for [condition]
```

**Example:**
```
Show total sales amount grouped by product category for the year 2025
```

---

### **Template 4: Report Query**
```
Generate a report showing [metrics] for [entity] in [time period]
```

**Example:**
```
Generate a report showing total revenue, order count, and average order value for each month in 2025
```

---

## 🚀 Quick Start Prompts

Copy and paste these to get started immediately:

### 1️⃣ Basic User Query
```
Get all users who signed up in 2025
```

### 2️⃣ Sales Analysis
```
Show total sales grouped by month for 2025
```

### 3️⃣ Active Users
```
Find users who logged in within the last 7 days
```

### 4️⃣ Top Products
```
Show top 5 best-selling products by quantity sold
```

### 5️⃣ Customer Orders
```
Get all orders for customer with email 'john@example.com'
```

---

## 📊 Expected Response Format

The AI will generate SQL queries like:

```sql
-- Query to get all users who signed up in 2025
SELECT 
    user_id,
    username,
    email,
    signup_date
FROM users
WHERE YEAR(signup_date) = 2025
ORDER BY signup_date DESC;
```

**Plus explanations:**
- What the query does
- Which tables it uses
- How it filters/sorts data
- Best practices applied

---

## ⚡ Response Time

- **First query:** 60-120 seconds (model loading)
- **Subsequent queries:** 30-90 seconds

This is normal! The AI is analyzing your prompt and generating optimized SQL.

---

## ❓ Troubleshooting

### If you get a timeout error:
1. Try a **simpler prompt**
2. Wait for backend to fully start
3. Check if Ollama is running
4. Refresh the page and try again

### If the SQL doesn't match your needs:
1. Add more **specific details** to your prompt
2. Mention **table names** if you know them
3. Specify **column names** you want
4. Include **conditions** clearly

---

## 🎯 Your Turn!

**Try these prompts now:**

1. Open: http://localhost:8081/frontend.html
2. Go to "📊 Generate SQL" section
3. Copy any prompt from above
4. Click "Generate SQL"
5. Wait 30-90 seconds
6. Get your SQL query! ✨

---

## 📝 Custom Prompts

Here are some industry-specific examples:

### E-commerce
```
Get all orders with total value greater than $1000 placed in the last month
Show products that are out of stock and need reordering
List customers who abandoned their shopping carts in the last 7 days
```

### SaaS Application
```
Find all premium subscribers whose subscription expires this month
Show daily active users for the last 30 days
Get all feature usage statistics grouped by user tier
```

### Financial System
```
Calculate total transactions per account for the current quarter
Find all transactions above $10,000 for compliance review
Show monthly revenue breakdown by payment method
```

### Healthcare/Medical
```
Get all patient appointments scheduled for next week
Find all prescriptions that need renewal in the next 30 days
Show doctor availability for the upcoming month
```

### Education Platform
```
List all students enrolled in courses starting in 2025
Show average test scores by course and semester
Find students who haven't logged in for more than 30 days
```

---

**Have fun generating SQL queries! 🎉**

Your AI assistant is ready to help you write optimized, production-ready SQL queries!

