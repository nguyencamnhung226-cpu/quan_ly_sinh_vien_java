# Phần mềm Quản lý Sinh viên (Java Swing + JDBC + SQL Server)

Đồ án môn **Lập trình hoàn thiện phần mềm** xây dựng ứng dụng desktop Java Swing kết nối cơ sở dữ liệu Microsoft SQL Server thông qua JDBC.

## 1. Đáp ứng yêu cầu đồ án
- **Ngôn ngữ & Giao diện:** Java + Swing (gồm 4 màn hình: `LoginForm`, `MainMenuForm`, `LopForm`, `SinhVienForm` — đáp ứng tối thiểu 03 form).
- **Chức năng đầy đủ:** Thêm, Sửa, Xóa, Tìm kiếm (theo mã SV, họ tên, email và lọc theo lớp), Làm mới dữ liệu và kiểm tra kết nối CSDL.
- **Kết nối SQL Server:** Sử dụng JDBC (`PreparedStatement`) với cơ sở dữ liệu `QLSV_SQL`.

## 2. Cấu trúc thư mục
- `database/QLSV_SQL.sql`: Script tạo CSDL, các bảng (`KHOA`, `LOP`, `SINHVIEN`, `TAIKHOAN`) và dữ liệu mẫu.
- `src/config/DBConnection.java`: Cấu hình kết nối JDBC tới SQL Server.
- `src/model/`: Các lớp thực thể (`SinhVien`, `Lop`, `TaiKhoan`).
- `src/dao/`: Các lớp truy vấn CSDL (`SinhVienDAO`, `LopDAO`, `TaiKhoanDAO`).
- `src/ui/`: Các form giao diện Swing (`LoginForm`, `MainMenuForm`, `LopForm`, `SinhVienForm`).
- `lib/`: Đặt file thư viện `mssql-jdbc-*.jar` vào đây và thêm vào **Libraries** của project.

## 3. Hướng dẫn chạy nhanh
1. Mở SQL Server Management Studio (SSMS), chạy toàn bộ script trong `database/QLSV_SQL.sql`.
2. Mở file `src/config/DBConnection.java`, kiểm tra `USERNAME` / `PASSWORD` (hoặc chuỗi kết nối) cho khớp với SQL Server trên máy.
3. Tạo project Java trong NetBeans / IntelliJ / Eclipse, copy thư mục `src` và thêm `mssql-jdbc-*.jar` vào classpath.
4. Chạy `ui.LoginForm` (tài khoản mặc định: `admin` / `123456`).
