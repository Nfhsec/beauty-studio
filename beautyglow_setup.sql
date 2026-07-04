-- =====================================================================
-- BeautyGlow - Beauty Studio Management System
-- Database Setup Script
-- Engine: MySQL 8.x
-- =====================================================================

DROP DATABASE IF EXISTS beautyglow_db;
CREATE DATABASE beautyglow_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE beautyglow_db;

-- ---------------------------------------------------------------------
-- Table: admin_users
-- ---------------------------------------------------------------------
CREATE TABLE admin_users (
    id_user       INT AUTO_INCREMENT PRIMARY KEY,
    username      VARCHAR(50)  NOT NULL UNIQUE,
    password      VARCHAR(255) NOT NULL,
    nama_lengkap  VARCHAR(100) NOT NULL,
    created_at    TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- Default admin login: username = admin, password = admin123
-- (hashed with SHA2-256 below; plain value is "admin123")
INSERT INTO admin_users (username, password, nama_lengkap) VALUES
('admin', SHA2('admin123', 256), 'Administrator BeautyGlow');

-- ---------------------------------------------------------------------
-- Table: pelanggan (Customer)
-- ---------------------------------------------------------------------
CREATE TABLE pelanggan (
    id_pelanggan    VARCHAR(10) PRIMARY KEY,
    nama            VARCHAR(100) NOT NULL,
    no_hp           VARCHAR(20)  NOT NULL,
    alamat          VARCHAR(255),
    jk              ENUM('L','P'),
    tanggal_daftar  DATE NOT NULL DEFAULT (CURRENT_DATE)
) ENGINE=InnoDB;

INSERT INTO pelanggan (id_pelanggan, nama, no_hp, alamat, jk, tanggal_daftar) VALUES
('C001', 'Sari Wulandari',   '081234567890', 'Jl. Sudirman No. 123, Jakarta',   'P', '2024-01-15'),
('C002', 'Ayu Lestari',      '081234567891', 'Jl. Gatot Subroto No. 45, Jakarta', 'P', '2024-02-20'),
('C003', 'Dewi Kartika',     '081234567892', 'Jl. Thamrin No. 78, Jakarta',     'P', '2024-03-10'),
('C004', 'Rina Susilowati',  '085678901234', 'Jl. Merdeka No. 56, Bandung',     'P', '2024-04-05'),
('C005', 'Maya Putri',       '087654321098', 'Jl. Ahmad Yani No. 89, Surabaya', 'P', '2024-05-12');

-- ---------------------------------------------------------------------
-- Table: pegawai (Employee)
-- ---------------------------------------------------------------------
CREATE TABLE pegawai (
    id_pegawai     VARCHAR(10) PRIMARY KEY,
    nama           VARCHAR(100) NOT NULL,
    posisi         VARCHAR(50)  NOT NULL,
    no_hp          VARCHAR(20),
    status_aktif   TINYINT(1) NOT NULL DEFAULT 1
) ENGINE=InnoDB;

INSERT INTO pegawai (id_pegawai, nama, posisi, no_hp, status_aktif) VALUES
('P001', 'Nina Kurniawati', 'Terapis', '081211112222', 1),
('P002', 'Siti Aminah',     'Terapis', '081233334444', 1),
('P003', 'Rudi Hartono',    'Kasir',   '081255556666', 1);

-- ---------------------------------------------------------------------
-- Table: treatment (Service)
-- ---------------------------------------------------------------------
CREATE TABLE treatment (
    id_treatment     VARCHAR(10) PRIMARY KEY,
    nama_treatment   VARCHAR(100) NOT NULL,
    kategori         VARCHAR(50),
    harga            DECIMAL(12,2) NOT NULL,
    durasi_menit     INT NOT NULL
) ENGINE=InnoDB;

INSERT INTO treatment (id_treatment, nama_treatment, kategori, harga, durasi_menit) VALUES
('T001', 'Facial Basic',       'Facial',  150000, 60),
('T002', 'Facial Premium',     'Facial',  250000, 90),
('T003', 'Body Massage',       'Massage', 200000, 60),
('T004', 'Hair Spa',           'Hair',    175000, 75),
('T005', 'Manicure & Pedicure','Nail',    120000, 45);

-- ---------------------------------------------------------------------
-- Table: transaksi (Transaction header)
-- ---------------------------------------------------------------------
CREATE TABLE transaksi (
    id_transaksi   VARCHAR(15) PRIMARY KEY,
    tanggal        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_pelanggan   VARCHAR(10) NOT NULL,
    id_pegawai     VARCHAR(10),
    total          DECIMAL(12,2) NOT NULL,
    bayar          DECIMAL(12,2) NOT NULL,
    kembalian      DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_transaksi_pelanggan
        FOREIGN KEY (id_pelanggan) REFERENCES pelanggan(id_pelanggan)
        ON DELETE RESTRICT ON UPDATE CASCADE,
    CONSTRAINT fk_transaksi_pegawai
        FOREIGN KEY (id_pegawai) REFERENCES pegawai(id_pegawai)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT INTO transaksi (id_transaksi, tanggal, id_pelanggan, id_pegawai, total, bayar, kembalian) VALUES
('TRX0001', '2024-06-01 10:00:00', 'C001', 'P001', 350000, 400000, 50000),
('TRX0002', '2024-06-02 13:30:00', 'C002', 'P002', 200000, 200000, 0);

-- ---------------------------------------------------------------------
-- Table: transaksi_item (Transaction line items)
-- ---------------------------------------------------------------------
CREATE TABLE transaksi_item (
    id_item        INT AUTO_INCREMENT PRIMARY KEY,
    id_transaksi   VARCHAR(15) NOT NULL,
    id_treatment   VARCHAR(10) NOT NULL,
    qty            INT NOT NULL DEFAULT 1,
    harga_satuan   DECIMAL(12,2) NOT NULL,
    subtotal       DECIMAL(12,2) NOT NULL,
    CONSTRAINT fk_item_transaksi
        FOREIGN KEY (id_transaksi) REFERENCES transaksi(id_transaksi)
        ON DELETE CASCADE ON UPDATE CASCADE,
    CONSTRAINT fk_item_treatment
        FOREIGN KEY (id_treatment) REFERENCES treatment(id_treatment)
        ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

INSERT INTO transaksi_item (id_transaksi, id_treatment, qty, harga_satuan, subtotal) VALUES
('TRX0001', 'T001', 1, 150000, 150000),
('TRX0001', 'T003', 1, 200000, 200000),
('TRX0002', 'T003', 1, 200000, 200000);

-- =====================================================================
-- End of setup script
-- =====================================================================
