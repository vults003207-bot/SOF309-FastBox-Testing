-- Đổi mật khẩu của tất cả tài khoản từ mã băm SHA-256 sang mật khẩu thường
USE QuanLyQuanAn;
GO
UPDATE Users SET Password = '123456';
GO
SELECT UserId, Username, Password, Role FROM Users;
