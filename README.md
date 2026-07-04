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
- **Build:** Plain javac compilation

## Demo Credentials

- **Username:** admin
- **Password:** admin123

## Sample Data

The application comes pre-loaded with sample data:

- **5 Customers** - Sample customer records
- **5 Employees** - Terapis and staff members
- **10 Treatments** - Facial, massage, hair, nail, and makeup services

## Project Structure

```
src/main/java/com/beautyglow/
├── Main.java                     # Entry point
├── model/                        # Entity classes
│   ├── Customer.java
│   ├── Employee.java
│   ├── Treatment.java
│   ├── Transaction.java
│   ├── TransactionItem.java
│   └── AdminUser.java
├── dao/                          # Data Access Layer
│   ├── CustomerDao.java
│   ├── EmployeeDao.java
│   ├── TreatmentDao.java
│   ├── TransactionDao.java
│   └── impl/                    # In-memory implementations
│       ├── InMemoryCustomerDao.java
│       ├── InMemoryEmployeeDao.java
│       ├── InMemoryTreatmentDao.java
│       └── InMemoryTransactionDao.java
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
    ├── IdGenerator.java
    ├── ValidationUtil.java
    └── PrintUtil.java
```

## Design Decisions

- **DAO Pattern:** Interfaces allow swapping to MySQL implementation without changing business logic
- **In-Memory Storage:** No database setup required for development/demos
- **Elegant UI:** Custom styling with blush pink/rose gold color palette

## Printing

Receipts and reports use Java's `PrinterJob` API for system printer integration. If no printer is available, a print preview is shown instead.
