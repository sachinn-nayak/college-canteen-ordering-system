# 1. Title Page

**Project Title:** College Canteen Ordering System  
**Course:** [Enter Course Name]  
**Student Name:** [Enter Student Name]  
**Roll Number:** [Enter Roll Number]  
**Department:** [Enter Department]  
**College:** [Enter College Name]  
**Submitted To:** [Faculty Name]  
**Submission Date:** [Date]

---

# 2. Overview

The objective of this project is to digitize the canteen ordering process using a Java Swing GUI application connected to a relational database.  
The system allows canteen staff to:
- authenticate using username/password,
- select food items with quantity,
- view live running total before checkout,
- generate final bill with tax,
- store transactions in database,
- and automatically reduce inventory stock.

This reduces manual billing errors, improves speed, and maintains accurate stock records.

---

# 3. Flow Diagram

Use the following workflow diagram in your report:

```text
Start
  |
  v
Login Window (Username + Password)
  |
  |-- Invalid -> Show Error -> Login Window
  |
  v
Order Dashboard
  |
  v
Select Items + Enter Quantity + Student ID
  |
  v
Running Total Updated in Real-Time
  |
  v
Click Place Order
  |
  v
Calculate Subtotal + Tax (5%) + Final Total
  |
  v
Store Transaction in DB
  |
  v
Update Inventory (Stock Decrement)
  |
  v
Show Receipt Dialog
  |
  v
End
```

---

# 4. Swing Components Used

- `JFrame`: Main windows (`LoginFrame`, `OrderDashboardFrame`)
- `JLabel`: Field labels, running total display
- `JTextField`: Username and Student ID input
- `JPasswordField`: Password input
- `JCheckBox`: Item selection
- `JSpinner`: Quantity selection
- `JButton`: Login and Place Order actions
- `JPanel`: Grouping and arranging components
- `JScrollPane`: Scrollable item list area
- `JOptionPane`: Messages, errors, and receipt popup
- Layout managers: `BorderLayout`, `GridLayout`, `BoxLayout`

---

# 5. Event Handling

The system follows event-driven programming:

1. **Login Button Click**
   - Reads username/password
   - Calls `AuthService.validateUser()`
   - Opens dashboard if valid, else shows error dialog

2. **Checkbox Selection**
   - Enables/disables quantity spinner for that item
   - Triggers running total recalculation

3. **Spinner Value Change**
   - Updates running total immediately

4. **Place Order Button Click**
   - Validates Student ID and selected items
   - Computes subtotal, tax, and final total
   - Saves transaction + line items in DB
   - Updates inventory stock
   - Shows receipt summary dialog

---

# 6. Program Code

The source code is organized package-wise:
- `canteen.ui` for GUI screens
- `canteen.service` for business logic
- `canteen.db` for database connection
- `canteen.model` for data structures

Include the full source from:
- `src/canteen/Main.java`
- `src/canteen/ui/LoginFrame.java`
- `src/canteen/ui/OrderDashboardFrame.java`
- `src/canteen/service/AuthService.java`
- `src/canteen/service/OrderService.java`
- `src/canteen/db/DBConnection.java`
- `src/canteen/model/FoodItem.java`
- `src/canteen/model/OrderItem.java`

---

# 7. Screenshots

Add screenshots for:

1. Login page (before authentication)
2. Successful login and order dashboard
3. Running total update when selecting items
4. Receipt summary dialog after placing order
5. Database tables (`transactions`, `inventory`) showing updated records

Suggested captions:
- "Figure 1: Login Screen"
- "Figure 2: Item Selection and Running Total"
- "Figure 3: Final Receipt Dialog"
- "Figure 4: Transactions Table Entry"
- "Figure 5: Inventory Stock Updated"

---

# 8. References

1. Oracle Java Swing Documentation: https://docs.oracle.com/javase/tutorial/uiswing/
2. JDBC Basics: https://docs.oracle.com/javase/tutorial/jdbc/
3. MySQL Documentation: https://dev.mysql.com/doc/

If you used online tutorials, include exact links and access dates.
