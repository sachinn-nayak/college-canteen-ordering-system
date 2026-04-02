# Project Setup Documentation (Share with Friends)

This guide helps a new user set up and run the **College Canteen Ordering System** on Windows.

## 1) What this project needs

- Java (JDK 8 or above)
- MySQL Server 8.x
- MySQL JDBC Driver (`mysql-connector-j-8.4.0.jar`)

## 2) Get the project files

Share the project folder with your friend (zip or copy), including:

- `src/`
- `schema.sql`
- `README.md`
- `PROJECT_SETUP_DOCUMENTATION.md`

Optional folders:
- `lib/` (recommended: include connector jar here)
- `out/` (compiled classes; can be regenerated)

## 3) Install MySQL

If MySQL is not installed:

1. Install **MySQL Server 8.0**
2. During setup:
   - Keep port `3306`
   - Set root password (remember it)
   - Configure as Windows service (`MySQL80`)

## 4) Run database script

Open PowerShell in project root and run:

```powershell
Get-Content ".\schema.sql" | & "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p
```

Enter root password when prompted.

Verify tables:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "USE canteen_db; SHOW TABLES;"
```

Expected tables:
- `users`
- `inventory`
- `transactions`
- `transaction_items`

## 5) Add JDBC connector jar

Create `lib` folder (if not present) and download connector:

```powershell
mkdir lib -ErrorAction SilentlyContinue
Invoke-WebRequest -Uri "https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/8.4.0/mysql-connector-j-8.4.0.jar" -OutFile ".\lib\mysql-connector-j-8.4.0.jar"
```

## 6) Configure DB credentials in code

Open `src/canteen/db/DBConnection.java` and set:

```java
private static final String URL = "jdbc:mysql://localhost:3306/canteen_db";
private static final String USER = "root";
private static final String PASSWORD = "your_mysql_root_password";
```

## 7) Compile and run

From project root:

```powershell
javac -cp ".;lib\mysql-connector-j-8.4.0.jar" -d out src\canteen\Main.java src\canteen\db\DBConnection.java src\canteen\model\FoodItem.java src\canteen\model\OrderItem.java src\canteen\service\AuthService.java src\canteen\service\OrderService.java src\canteen\ui\LoginFrame.java src\canteen\ui\OrderDashboardFrame.java
```

Run:

```powershell
java -cp "out;lib\mysql-connector-j-8.4.0.jar" canteen.Main
```

## 8) Default login for demo

- Username: `staff1`
- Password: `pass123`

## 9) Add more staff users (optional)

```sql
USE canteen_db;
INSERT INTO users (username, password) VALUES ('staff2', 'pass456');
INSERT INTO users (username, password) VALUES ('cashier1', 'cash123');
```

## 10) Troubleshooting

- **`mysql` is not recognized**
  - Use full path:
  - `C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe`

- **Login shows "Error while validating user."**
  - Check `DBConnection.java` password
  - Ensure MySQL service is running
  - Ensure connector jar exists in `lib`
  - Recompile after any code/config change

- **`Communications link failure`**
  - MySQL service is stopped or wrong port
  - Confirm server is running on `localhost:3306`

- **`Access denied for user 'root'`**
  - Wrong root password in `DBConnection.java`

## 11) Recommended way to share

Share as a zip with this structure:

```text
Java Project/
  src/
  lib/mysql-connector-j-8.4.0.jar
  schema.sql
  README.md
  PROJECT_SETUP_DOCUMENTATION.md
```

Your friend only needs to:
1. Run schema
2. Update DB password in `DBConnection.java`
3. Compile and run
