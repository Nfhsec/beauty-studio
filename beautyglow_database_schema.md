# BeautyGlow — Database Schema Documentation

Database name: `beautyglow_db`
Engine: MySQL 8.x (InnoDB, for foreign key support)
Character set: `utf8mb4`

---

## 1. Entity Relationship Overview

```
pelanggan (1) ────< (N) transaksi (N) >──── (1) pegawai
                         │
                         │ (1)
                         ∨
                    (N) transaksi_item (N) >──── (1) treatment

admin_users  (standalone — used only for Login, not related to other tables)
```

**Relationship summary:**
- One **Pelanggan** (customer) can have many **Transaksi** (transactions).
- One **Pegawai** (employee) can be assigned to many **Transaksi** (nullable — a transaction may have no assigned employee).
- One **Transaksi** has many **Transaksi_Item** (line items — one per treatment purchased in that transaction).
- One **Treatment** can appear in many **Transaksi_Item** across different transactions.
- **Admin_Users** is independent, used only for the Login use case.

---

## 2. Table: `admin_users`

Stores the login credentials for the Admin actor (single-role system — no other user types).

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id_user` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` | Internal numeric ID |
| `username` | `VARCHAR(50)` | `NOT NULL`, `UNIQUE` | Login username |
| `password` | `VARCHAR(255)` | `NOT NULL` | Password (hashed — see Section 6 note) |
| `nama_lengkap` | `VARCHAR(100)` | `NOT NULL` | Display name of the admin |
| `created_at` | `TIMESTAMP` | `DEFAULT CURRENT_TIMESTAMP` | Record creation time |

---

## 3. Table: `pelanggan` (Customer)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id_pelanggan` | `VARCHAR(10)` | `PRIMARY KEY` | e.g. `C001`, `C002` |
| `nama` | `VARCHAR(100)` | `NOT NULL` | Customer name |
| `no_hp` | `VARCHAR(20)` | `NOT NULL` | Phone number |
| `alamat` | `VARCHAR(255)` | `NULL` | Address |
| `jk` | `ENUM('L','P')` | `NULL` | Gender (L = Laki-laki, P = Perempuan) |
| `tanggal_daftar` | `DATE` | `NOT NULL`, `DEFAULT (CURRENT_DATE)` | Registration date |

---

## 4. Table: `pegawai` (Employee)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id_pegawai` | `VARCHAR(10)` | `PRIMARY KEY` | e.g. `P001`, `P002` |
| `nama` | `VARCHAR(100)` | `NOT NULL` | Employee name |
| `posisi` | `VARCHAR(50)` | `NOT NULL` | Position, e.g. "Terapis", "Kasir" |
| `no_hp` | `VARCHAR(20)` | `NULL` | Phone number |
| `status_aktif` | `TINYINT(1)` | `NOT NULL`, `DEFAULT 1` | 1 = active, 0 = inactive |

---

## 5. Table: `treatment` (Service)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id_treatment` | `VARCHAR(10)` | `PRIMARY KEY` | e.g. `T001`, `T002` |
| `nama_treatment` | `VARCHAR(100)` | `NOT NULL` | Treatment/service name |
| `kategori` | `VARCHAR(50)` | `NULL` | e.g. "Facial", "Massage", "Hair" |
| `harga` | `DECIMAL(12,2)` | `NOT NULL` | Price per session |
| `durasi_menit` | `INT` | `NOT NULL` | Duration in minutes |

---

## 6. Table: `transaksi` (Transaction — header)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id_transaksi` | `VARCHAR(15)` | `PRIMARY KEY` | e.g. `TRX0001` |
| `tanggal` | `DATETIME` | `NOT NULL`, `DEFAULT CURRENT_TIMESTAMP` | Transaction date/time |
| `id_pelanggan` | `VARCHAR(10)` | `NOT NULL`, `FOREIGN KEY → pelanggan(id_pelanggan)` | Customer for this transaction |
| `id_pegawai` | `VARCHAR(10)` | `NULL`, `FOREIGN KEY → pegawai(id_pegawai)` | Employee assigned (optional) |
| `total` | `DECIMAL(12,2)` | `NOT NULL` | Sum of all line items |
| `bayar` | `DECIMAL(12,2)` | `NOT NULL` | Amount paid by customer |
| `kembalian` | `DECIMAL(12,2)` | `NOT NULL` | Change given (`bayar - total`) |

**Foreign key behavior:** `ON DELETE RESTRICT` for both FKs — a customer/employee referenced by an existing transaction cannot be deleted (protects transaction history integrity). This is intentional and matches real-world bookkeeping requirements.

---

## 7. Table: `transaksi_item` (Transaction line items)

| Column | Type | Constraints | Description |
|---|---|---|---|
| `id_item` | `INT` | `PRIMARY KEY`, `AUTO_INCREMENT` | Internal line item ID |
| `id_transaksi` | `VARCHAR(15)` | `NOT NULL`, `FOREIGN KEY → transaksi(id_transaksi)`, `ON DELETE CASCADE` | Parent transaction |
| `id_treatment` | `VARCHAR(10)` | `NOT NULL`, `FOREIGN KEY → treatment(id_treatment)` | Treatment purchased |
| `qty` | `INT` | `NOT NULL`, `DEFAULT 1` | Quantity |
| `harga_satuan` | `DECIMAL(12,2)` | `NOT NULL` | Price at time of transaction (snapshot — protects history if treatment price changes later) |
| `subtotal` | `DECIMAL(12,2)` | `NOT NULL` | `harga_satuan * qty` |

**Why `harga_satuan` is stored here too (not just looked up from `treatment`):** if the admin edits a treatment's price later, old transaction records must keep showing the price that was actually charged at the time — this is a standard bookkeeping/audit requirement, not overengineering.

---

## 8. Notes for This Student Project

- **Password storage:** for a real system, `password` should store a hash (e.g., SHA-256 or BCrypt), never plaintext. For simplicity in this student project, a basic hash (e.g., `SHA2(..., 256)` in MySQL, or `MessageDigest` in Java) is acceptable — plaintext is discouraged even for a demo, but no need for a full BCrypt library setup.
- **IDs as `VARCHAR` with prefixes** (`C001`, `P001`, `T001`, `TRX0001`) were kept instead of pure auto-increment integers to match the IDs already visible in the existing in-memory version's UI/seed data — this avoids a mismatch between what's on screen and what's taught in the report/documentation.
- **No stored procedures, triggers, or views** are used — plain tables and application-level logic (in `service/` classes) are enough and easier to explain in a defense/demo session, consistent with the "no overengineering" principle from the coding phase.
