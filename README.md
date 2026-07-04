# BeautyGlow - Beauty Studio Management System

A desktop application for managing beauty studio/salon operations including customer management, employee management, treatment services, transactions, and reports.

## Features

- **Login Authentication** - Secure admin login
- **Customer Management (CRUD)** - Add, edit, delete, and search customers
- **Employee Management (CRUD)** - Manage terapis and staff
- **Treatment Management (CRUD)** - Manage beauty services with pricing
- **Transaction Processing** - Record bookings and payments, print receipts
- **Reports** - Customer, treatment, transaction, and revenue reports with printing support

## Tech Stack

- **Language:** Java 17
- **GUI Framework:** Swing (Nimbus Look & Feel)
- **Architecture:** DAO pattern with in-memory storage (MySQL-ready)
- **Database:** MySQL 8.x (optional, for persistent storage)
- **Build:** Plain javac compilation

## How to Build & Run

### Build

```bash
./build.sh
```

### Run (In-Memory Mode - Default)

```bash
java -cp build com.beautyglow.Main
```

This runs with in-memory storage. Data will be lost when the app closes.

## MySQL Setup (Optional)

For persistent storage, follow these steps:

### 1. Install MySQL

Make sure MySQL 8.x is installed and running on your system.

### 2. Run the Database Setup Script

```bash
mysql -u root -p < beautyglow_setup.sql
```

This creates the `beautyglow_db` database with all tables and seed data.

### 3. Configure Database Connection

Edit `src/main/resources/db.properties`:

```properties
db.url=jdbc:mysql://localhost:3306/beautyglow_db?useSSL=false&serverTimezone=Asia/Jakarta
db.user=root
db.password=your_password_here
```

### 4. Enable Database Mode

Edit `src/main/java/com/beautyglow/config/AppConfig.java`:

```java
public static final boolean USE_DATABASE = true;
```

### 5. Download MySQL Connector

Download `mysql-connector-j.jar` from:
https://dev.mysql.com/downloads/connector/j/

### 6. Run with MySQL

```bash
java -cp "build:/path/to/mysql-connector-j.jar" com.beautyglow.Main
```

## Demo Credentials

- **Username:** admin
- **Password:** admin123

## Sample Data

The application comes pre-loaded with sample data:

### In-Memory Mode
- **5 Customers** - Sample customer records
- **5 Employees** - Terapis and staff members
- **10 Treatments** - Facial, massage, hair, nail, and makeup services

### MySQL Mode (from beautyglow_setup.sql)
- **5 Customers** - Matching the in-memory sample
- **3 Employees** - With P001, P002, P003 IDs
- **5 Treatments** - Facial Basic, Facial Premium, Body Massage, Hair Spa, Manicure & Pedicure
- **2 Sample Transactions** - TRX0001 and TRX0002 with line items

## Project Structure

```
src/main/java/com/beautyglow/
├── Main.java                     # Entry point
├── config/
│   └── AppConfig.java            # Configuration (USE_DATABASE flag)
├── model/                        # Entity classes
│   ├── Customer.java
│   ├── Employee.java
│   ├── Treatment.java
│   ├── Transaction.java
│   ├── TransactionItem.java
│   └── AdminUser.java
├── dao/                          # Data Access Layer
│   ├── CustomerDao.java          # Interface
│   ├── EmployeeDao.java          # Interface
│   ├── TreatmentDao.java         # Interface
│   ├── TransactionDao.java       # Interface
│   └── impl/
│       ├── InMemoryCustomerDao.java     # In-memory implementation
│       ├── InMemoryEmployeeDao.java     # In-memory implementation
│       ├── InMemoryTreatmentDao.java     # In-memory implementation
│       ├── InMemoryTransactionDao.java  # In-memory implementation
│       ├── MySqlCustomerDao.java       # MySQL implementation
│       ├── MySqlEmployeeDao.java        # MySQL implementation
│       ├── MySqlTreatmentDao.java        # MySQL implementation
│       └── MySqlTransactionDao.java     # MySQL implementation
├── service/                      # Business Logic
│   ├── AuthService.java
│   ├── TransactionService.java
│   └── ReportService.java
├── ui/                           # Swing UI Components
│   ├── LoginFrame.java
│   ├── MainFrame.java
│   ├── CustomerPanel.java
│   ├── EmployeePanel.java
│   ├── TreatmentPanel.java
│   ├── TransactionPanel.java
│   └── ReportPanel.java
└── util/                         # Utilities
    ├── UIStyle.java
    ├── DbConnection.java          # Database connection utility
    ├── IdGenerator.java          # ID generation (in-memory + DB)
    ├── ValidationUtil.java
    └── PrintUtil.java

src/main/resources/
└── db.properties                 # Database configuration
```

## Design Decisions

- **DAO Pattern:** Interfaces allow swapping between in-memory and MySQL implementations without changing business logic or GUI
- **In-Memory Storage:** No database setup required for development/demos (default mode)
- **MySQL Support:** Set `AppConfig.USE_DATABASE = true` to persist data
- **Elegant UI:** Custom styling with blush pink/rose gold color palette
- **Indonesian UI:** All labels in Indonesian per original specification
- **English Code:** All code, comments, and class names in English
- **Plain JDBC:** No ORM or connection pooling - simple PreparedStatement-based code for easy explanation

## Printing

Receipts and reports use Java's `PrinterJob` API for system printer integration. If no printer is available, a print preview is shown instead.

## Database Schema

See `beautyglow_database_schema.md` for complete schema documentation.

Key tables:
- `admin_users` - Admin login credentials (SHA-256 hashed passwords)
- `pelanggan` - Customer records
- `pegawai` - Employee/staff records
- `treatment` - Service/treatment definitions
- `transaksi` - Transaction headers
- `transaksi_item` - Transaction line items

## Switching Between Modes

| Setting | In-Memory Mode | Database Mode |
|---------|---------------|---------------|
| AppConfig.USE_DATABASE | `false` | `true` |
| Data persistence | Lost on close | Preserved |
| Database required | No | Yes |
| Seed data | Auto-loaded | From SQL script |
