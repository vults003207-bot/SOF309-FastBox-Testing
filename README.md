# QuanLyQuanAn – Nhóm 4 (Dự án Java 1)

Website quản lý cửa hàng đồ ăn nhanh đóng gói: **Java Servlet/JSP + JDBC + SQL Server**
(JDK 21 · Tomcat 10.1 · Maven).

## 1. Tạo cơ sở dữ liệu
1. Mở **SSMS**, mở file `database/QuanLyQuanAn.sql` → **Execute** (F5).
   Script tự xóa CSDL cũ (nếu có) và tạo lại 6 bảng + dữ liệu mẫu.
2. Bật kết nối TCP: **SQL Server Configuration Manager** → SQL Server Network Configuration →
   Protocols for SQLEXPRESS / MSSQLSERVER → **TCP/IP = Enabled** → IPAll: TCP Port = **1433** → Restart SQL Server.
3. Bật đăng nhập bằng `sa`: SSMS → chuột phải server → Properties → Security →
   **SQL Server and Windows Authentication mode**; Security → Logins → sa → đặt mật khẩu, Status = Enabled.

## 2. Mở project trong Eclipse
1. **File → Import → Maven → Existing Maven Projects** → chọn thư mục `QuanLyQuanAn` → Finish.
   (Lần đầu Eclipse tải thư viện từ Internet, chờ thanh tiến trình chạy xong.)
2. Sửa mật khẩu SQL Server trong `src/main/java/com/fastbox/utils/DBContext.java`
   (`USER`, `PASSWORD`; nếu dùng SQL Express có tên instance khác thì sửa `URL`).
3. Chuột phải project → **Maven → Update Project…** → OK.
4. Chuột phải project → **Run As → Run on Server** → chọn **Tomcat v10.1** (JRE: jdk-21) → Finish.
5. Mở: **http://localhost:8080/QuanLyQuanAn/**

## 3. Tài khoản mẫu (mật khẩu đều là `123456`)
| Username | Vai trò | Trang |
|---|---|---|
| admin | Admin | /admin/monan, hoadon, nhanvien, nhaphang, doanhthu |
| order01, order02 | Nhân viên Order | /order |
| chuanbi01, chuanbi02 | Nhân viên chuẩn bị đơn | /chuanbi |

## 4. Đáp ứng yêu cầu đề
- **Y1** Đăng nhập / đăng xuất: `LoginServlet`, `LogoutServlet`, HttpSession.
- **Y2** Phân quyền 3 vai trò: `filter/AuthFilter` chặn `/admin/*`, `/order`, `/chuanbi`.
- **Y3** CRUD: Món ăn, Nhân viên, Phiếu nhập, Hóa đơn.
- **Y4** Validate: client (HTML5 required/min/pattern + `assets/js/app.js`), server (`utils/Validator` + kiểm tra trong từng Servlet).

## 5. Đóng gói nộp bài (N3)
Chuột phải project → **Export → Web → WAR file** → lưu `QuanLyQuanAn.war`, rồi nén lại.
Triển khai: chép file `.war` vào thư mục `webapps` của Tomcat và chạy `bin/startup.bat`.

## Cấu trúc
```
src/main/java/com/fastbox
  utils/       DBContext, PasswordUtil (mật khẩu dạng thường), Validator
  model/       User, MonAn, HoaDon, ChiTietHoaDon, PhieuNhap, ChiTietPhieuNhap, CartItem, DoanhThuNgay
  dao/         UserDAO, MonAnDAO, HoaDonDAO, PhieuNhapDAO, ThongKeDAO
  controller/  BaseServlet, LoginServlet, LogoutServlet, DatMonServlet, ChuanBiServlet
  controller/admin/  MonAnServlet, HoaDonServlet, UserServlet, NhapHangServlet, DoanhThuServlet
  filter/      EncodingFilter (UTF-8), AuthFilter (phân quyền)
src/main/webapp
  WEB-INF/views/  login.jsp, order/, chuanbi/, admin/, common/
  assets/         css/style.css, js/app.js
database/QuanLyQuanAn.sql
```
