-- =====================================================================
-- CƠ SỞ DỮ LIỆU QUẢN LÝ SINH VIÊN (QLSV_SQL)
-- Hệ quản trị CSDL: Microsoft SQL Server
-- =====================================================================

IF DB_ID('QLSV_SQL') IS NULL
BEGIN
    CREATE DATABASE QLSV_SQL;
END
GO

USE QLSV_SQL;
GO

-- 1. Bảng Khoa
IF OBJECT_ID('dbo.KHOA', 'U') IS NOT NULL DROP TABLE dbo.KHOA;
CREATE TABLE dbo.KHOA (
    MaKhoa VARCHAR(20) NOT NULL PRIMARY KEY,
    TenKhoa NVARCHAR(100) NOT NULL,
    SoDienThoai VARCHAR(15) NULL,
    DiaChi NVARCHAR(200) NULL
);
GO

-- 2. Bảng Lớp
IF OBJECT_ID('dbo.LOP', 'U') IS NOT NULL DROP TABLE dbo.LOP;
CREATE TABLE dbo.LOP (
    MaLop VARCHAR(20) NOT NULL PRIMARY KEY,
    TenLop NVARCHAR(100) NOT NULL,
    MaKhoa VARCHAR(20) NOT NULL,
    NienKhoa VARCHAR(20) NULL,
    CONSTRAINT FK_LOP_KHOA FOREIGN KEY (MaKhoa) REFERENCES dbo.KHOA(MaKhoa)
        ON UPDATE CASCADE ON DELETE NO ACTION
);
GO

-- 3. Bảng Sinh viên
IF OBJECT_ID('dbo.SINHVIEN', 'U') IS NOT NULL DROP TABLE dbo.SINHVIEN;
CREATE TABLE dbo.SINHVIEN (
    MaSV VARCHAR(20) NOT NULL PRIMARY KEY,
    HoTen NVARCHAR(100) NOT NULL,
    NgaySinh DATE NOT NULL,
    GioiTinh NVARCHAR(10) NOT NULL CHECK (GioiTinh IN (N'Nam', N'Nữ', N'Khác')),
    Email VARCHAR(100) NULL,
    SoDienThoai VARCHAR(15) NULL,
    DiaChi NVARCHAR(200) NULL,
    MaLop VARCHAR(20) NOT NULL,
    DiemTB FLOAT NULL CHECK (DiemTB >= 0 AND DiemTB <= 10),
    CONSTRAINT FK_SINHVIEN_LOP FOREIGN KEY (MaLop) REFERENCES dbo.LOP(MaLop)
        ON UPDATE CASCADE ON DELETE NO ACTION
);
GO

-- 4. Bảng Tài khoản người dùng
IF OBJECT_ID('dbo.TAIKHOAN', 'U') IS NOT NULL DROP TABLE dbo.TAIKHOAN;
CREATE TABLE dbo.TAIKHOAN (
    TenDangNhap VARCHAR(50) NOT NULL PRIMARY KEY,
    MatKhau VARCHAR(100) NOT NULL,
    HoTen NVARCHAR(100) NOT NULL,
    VaiTro VARCHAR(20) NOT NULL CHECK (VaiTro IN ('ADMIN', 'USER'))
);
GO

-- Dữ liệu mẫu Khoa
INSERT INTO dbo.KHOA (MaKhoa, TenKhoa, SoDienThoai, DiaChi) VALUES
('CNTT', N'Công nghệ thông tin', '02438691001', N'Tòa nhà A - Khu giảng đường chính'),
('KT', N'Kinh tế & Quản trị', '02438691002', N'Tòa nhà B - Khu giảng đường chính'),
('NN', N'Ngôn ngữ Anh', '02438691003', N'Tòa nhà C - Khu giảng đường chính');
GO

-- Dữ liệu mẫu Lớp
INSERT INTO dbo.LOP (MaLop, TenLop, MaKhoa, NienKhoa) VALUES
('CNTT01', N'Công nghệ thông tin K19A', 'CNTT', '2025-2029'),
('CNTT02', N'Công nghệ thông tin K19B', 'CNTT', '2025-2029'),
('KT01', N'Kế toán - Tài chính K19A', 'KT', '2025-2029'),
('NN01', N'Tiếng Anh thương mại K19A', 'NN', '2025-2029');
GO

-- Dữ liệu mẫu Sinh viên
INSERT INTO dbo.SINHVIEN (MaSV, HoTen, NgaySinh, GioiTinh, Email, SoDienThoai, DiaChi, MaLop, DiemTB) VALUES
('SV001', N'Nguyễn Văn An', '2007-03-15', N'Nam', 'an.nv@sv.edu.vn', '0912345678', N'Hoàng Mai, Hà Nội', 'CNTT01', 8.4),
('SV002', N'Trần Thị Bình', '2007-07-22', N'Nữ', 'binh.tt@sv.edu.vn', '0912345679', N'Hai Bà Trưng, Hà Nội', 'CNTT01', 8.9),
('SV003', N'Lê Minh Cường', '2007-01-10', N'Nam', 'cuong.lm@sv.edu.vn', '0912345680', N'Hải Dương', 'CNTT02', 7.6),
('SV004', N'Phạm Thu Dung', '2007-11-05', N'Nữ', 'dung.pt@sv.edu.vn', '0912345681', N'Cầu Giấy, Hà Nội', 'KT01', 8.1),
('SV005', N'Hoàng Gia Huy', '2007-05-19', N'Nam', 'huy.hg@sv.edu.vn', '0912345682', N'Thanh Xuân, Hà Nội', 'NN01', 7.8);
GO

-- Dữ liệu mẫu Tài khoản (mật khẩu demo cho đồ án sinh viên)
INSERT INTO dbo.TAIKHOAN (TenDangNhap, MatKhau, HoTen, VaiTro) VALUES
('admin', '123456', N'Quản trị hệ thống', 'ADMIN'),
('giangvien', '123456', N'Cán bộ quản lý đào tạo', 'USER');
GO
