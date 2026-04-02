# College Canteen Ordering System (Java Swing + MySQL)

This project is a desktop GUI application for canteen staff to:
- log in using credentials from a database table,
- select food items and quantities,
- see a live running total,
- place orders with 5% tax,
- store transactions in the database,
- and decrement inventory stock.

## Project Structure

- `src/canteen/Main.java` - app entry point
- `src/canteen/ui/LoginFrame.java` - login screen
- `src/canteen/ui/OrderDashboardFrame.java` - order selection + checkout UI
- `src/canteen/service/AuthService.java` - login validation service
- `src/canteen/service/OrderService.java` - order + DB transaction logic
- `src/canteen/model/*` - data models
- `src/canteen/db/DBConnection.java` - JDBC connection config
- `schema.sql` - database schema + sample seed data
- `REPORT_TEMPLATE.md` - report content with required sections

## Prerequisites

1. Java 8+ installed
2. MySQL installed and running
3. MySQL JDBC driver (`mysql-connector-j`) added to classpath

## Setup

1. Run SQL script:
   - Open MySQL client
   - Execute `schema.sql`

2. Update DB credentials in:
   - `src/canteen/db/DBConnection.java`

3. Compile:
   - `javac -cp ".;mysql-connector-j-8.x.x.jar" -d out src\canteen\Main.java src\canteen\db\DBConnection.java src\canteen\model\FoodItem.java src\canteen\model\OrderItem.java src\canteen\service\AuthService.java src\canteen\service\OrderService.java src\canteen\ui\LoginFrame.java src\canteen\ui\OrderDashboardFrame.java`

4. Run:
   - `java -cp "out;mysql-connector-j-8.x.x.jar" canteen.Main`

## Demo Credentials

- Username: `staff1`
- Password: `pass123`

## Setup Documentation for Sharing

If you want to share this project with friends/classmates, use:

- `PROJECT_SETUP_DOCUMENTATION.md`

It contains complete Windows setup, MySQL setup, connector setup, run commands, and troubleshooting.
