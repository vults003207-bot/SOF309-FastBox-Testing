-- =============================================
-- CSDL: Hệ thống quản lý cửa hàng đồ ăn nhanh đóng gói (SQL Server)
-- Đặt tên theo Lab 2: Users, MonAn, HoaDon, ChiTietHoaDon
-- Bổ sung chức năng Nhập hàng: PhieuNhap, ChiTietPhieuNhap
-- =============================================
USE master;
GO
-- Xóa CSDL cũ nếu đã có (chạy lại script nhiều lần được)
IF DB_ID('QuanLyQuanAn') IS NOT NULL
BEGIN
    ALTER DATABASE QuanLyQuanAn SET SINGLE_USER WITH ROLLBACK IMMEDIATE;
    DROP DATABASE QuanLyQuanAn;
END
GO
CREATE DATABASE QuanLyQuanAn;
GO
USE QuanLyQuanAn;
GO

-- Users: người dùng hệ thống
--   ADMIN   : Quản trị viên
--   ORDER   : Nhân viên Order (xem menu, đặt món theo hóa đơn)
--   CHUANBI : Nhân viên chuẩn bị đơn (hâm nóng, lấy hàng, đóng gói)
CREATE TABLE Users (
    UserId       INT IDENTITY(1,1) PRIMARY KEY,
    FullName     NVARCHAR(100) NOT NULL,
    Username     VARCHAR(50)   NOT NULL UNIQUE,
    Password     VARCHAR(255)  NOT NULL,
    PhoneNumber  VARCHAR(15),
    Role         VARCHAR(20)   NOT NULL
                 CHECK (Role IN ('ADMIN', 'ORDER', 'CHUANBI')),
    Status       BIT           NOT NULL DEFAULT 1   -- 1: hoạt động, 0: khóa
);

-- Món ăn (sản phẩm đóng gói bán tại cửa hàng)
CREATE TABLE MonAn (
    MaMon       INT IDENTITY(1,1) PRIMARY KEY,
    TenMon      NVARCHAR(100)  NOT NULL,
    LoaiMon     NVARCHAR(50),                        -- Khô gà, Bánh bao, Nước đóng chai...
    DonGia      DECIMAL(18,0)  NOT NULL CHECK (DonGia >= 0),   -- giá bán
    DonViTinh   NVARCHAR(20),                        -- Hũ, Túi, Hộp, Gói, Cái, Chai
    SoLuongTon  INT            NOT NULL DEFAULT 0 CHECK (SoLuongTon >= 0),
    HinhAnh     VARCHAR(255),
    TrangThai   BIT            NOT NULL DEFAULT 1    -- 1: đang bán, 0: ngừng bán
);

-- Hóa đơn bán (do Nhân viên Order lập; UserId = người lập)
CREATE TABLE HoaDon (
    MaHD           INT IDENTITY(1,1) PRIMARY KEY,
    UserId         INT           NOT NULL REFERENCES Users(UserId),
    SoBan          NVARCHAR(20),                     -- NULL nếu khách mua mang đi
    NgayTao        DATETIME      NOT NULL DEFAULT GETDATE(),
    NgayThanhToan  DATETIME,
    TongTien       DECIMAL(18,0) NOT NULL DEFAULT 0,
    TrangThaiHD    NVARCHAR(30)  NOT NULL DEFAULT N'Chưa thanh toán'
                   CHECK (TrangThaiHD IN (N'Chưa thanh toán', N'Đã thanh toán', N'Đã hủy'))
);

-- Chi tiết hóa đơn (từng món; Nhân viên chuẩn bị đơn cập nhật TrangThaiMon)
CREATE TABLE ChiTietHoaDon (
    MaCTHD        INT IDENTITY(1,1) PRIMARY KEY,
    MaHD          INT           NOT NULL REFERENCES HoaDon(MaHD) ON DELETE CASCADE,
    MaMon         INT           NOT NULL REFERENCES MonAn(MaMon),
    SoLuong       INT           NOT NULL CHECK (SoLuong > 0),
    DonGia        DECIMAL(18,0) NOT NULL,           -- giá tại thời điểm bán
    GhiChu        NVARCHAR(200),                    -- hâm nóng, thêm túi, thêm đá...
    TrangThaiMon  NVARCHAR(30)  NOT NULL DEFAULT N'Chờ chuẩn bị'
                  CHECK (TrangThaiMon IN (N'Chờ chuẩn bị', N'Đang chuẩn bị', N'Đã xong'))
);

-- Phiếu nhập hàng (do Admin lập)
CREATE TABLE PhieuNhap (
    MaPN        INT IDENTITY(1,1) PRIMARY KEY,
    UserId      INT           NOT NULL REFERENCES Users(UserId),
    NhaCungCap  NVARCHAR(100) NOT NULL,
    NgayNhap    DATETIME      NOT NULL DEFAULT GETDATE(),
    TongTien    DECIMAL(18,0) NOT NULL DEFAULT 0,
    GhiChu      NVARCHAR(200)
);

-- Chi tiết phiếu nhập (mỗi dòng = 1 mặt hàng nhập về)
CREATE TABLE ChiTietPhieuNhap (
    MaCTPN     INT IDENTITY(1,1) PRIMARY KEY,
    MaPN       INT           NOT NULL REFERENCES PhieuNhap(MaPN) ON DELETE CASCADE,
    MaMon      INT           NOT NULL REFERENCES MonAn(MaMon),
    SoLuong    INT           NOT NULL CHECK (SoLuong > 0),
    GiaNhap    DECIMAL(18,0) NOT NULL CHECK (GiaNhap >= 0),
    HanSuDung  DATE                                 -- hạn sử dụng của lô hàng
);
GO

-- Dữ liệu mẫu
-- Mật khẩu lưu dạng thường. Mật khẩu của mọi tài khoản mẫu: 123456
INSERT INTO Users (FullName, Username, Password, PhoneNumber, Role) VALUES
 (N'Quản trị viên',  'admin',     '123456', '0900000001', 'ADMIN'),    -- UserId 1
 (N'Nguyễn Thị Lan', 'order01',   '123456', '0900000002', 'ORDER'),    -- UserId 2
 (N'Trần Văn Minh',  'chuanbi01', '123456', '0900000003', 'CHUANBI'),  -- UserId 3
 (N'Phạm Quốc Huy',  'order02',   '123456', '0912345678', 'ORDER'),    -- UserId 4
 (N'Võ Thị Mai',     'chuanbi02', '123456', '0987654321', 'CHUANBI');  -- UserId 5

INSERT INTO MonAn (TenMon, LoaiMon, DonGia, DonViTinh) VALUES
-- Khô gà
 (N'Khô gà lá chanh (hũ 200g)',         N'Khô gà',            65000, N'Hũ'),
 (N'Khô gà lá chanh (túi 100g)',        N'Khô gà',            35000, N'Túi'),
 (N'Khô gà cay (hũ 200g)',              N'Khô gà',            65000, N'Hũ'),
 (N'Khô gà bơ tỏi (hũ 200g)',           N'Khô gà',            70000, N'Hũ'),
 (N'Khô gà xé sợi mật ong (túi 100g)',  N'Khô gà',            38000, N'Túi'),
 -- Đồ đóng gói sẵn (chân gà, măng)
 (N'Chân gà sả tắc (hộp 300g)',         N'Đồ đóng gói sẵn',   55000, N'Hộp'),
 (N'Chân gà cay Tứ Xuyên (túi 100g)',   N'Đồ đóng gói sẵn',   20000, N'Túi'),
 (N'Chân gà rút xương ngâm sả (hộp)',   N'Đồ đóng gói sẵn',   69000, N'Hộp'),
 (N'Măng ớt (hũ 300g)',                 N'Đồ đóng gói sẵn',   30000, N'Hũ'),
 (N'Măng cay ăn liền (túi 100g)',       N'Đồ đóng gói sẵn',   15000, N'Túi'),
 (N'Măng chua ngâm tỏi ớt (hũ 500g)',   N'Đồ đóng gói sẵn',   45000, N'Hũ'),
 -- Bánh mì sandwich & bánh ngọt đóng gói
 (N'Bánh mì sandwich trứng',            N'Bánh mì & bánh ngọt', 22000, N'Cái'),
 (N'Bánh mì sandwich gà',               N'Bánh mì & bánh ngọt', 25000, N'Cái'),
 (N'Bánh mì sandwich thịt nguội phô mai', N'Bánh mì & bánh ngọt', 28000, N'Cái'),
 (N'Bánh bông lan kem (gói)',           N'Bánh mì & bánh ngọt', 10000, N'Gói'),
 (N'Bánh su kem (hộp 6 cái)',           N'Bánh mì & bánh ngọt', 30000, N'Hộp'),
 (N'Bánh croissant bơ (gói)',           N'Bánh mì & bánh ngọt', 18000, N'Gói'),
 -- Bánh bao đóng gói ăn ngay
 (N'Bánh bao nhân thịt trứng cút',      N'Bánh bao',           18000, N'Cái'),
 (N'Bánh bao xá xíu',                   N'Bánh bao',           20000, N'Cái'),
 (N'Bánh bao kim sa (gói 2 cái)',       N'Bánh bao',           25000, N'Gói'),
 (N'Bánh bao chay nhân đậu xanh',       N'Bánh bao',           12000, N'Cái'),
 -- Nước đóng chai
 (N'Nước suối (chai 500ml)',            N'Nước đóng chai',      7000, N'Chai'),
 (N'Coca-Cola (chai 390ml)',            N'Nước đóng chai',     12000, N'Chai'),
 (N'Pepsi (chai 390ml)',                N'Nước đóng chai',     12000, N'Chai'),
 (N'Trà xanh không độ (chai 455ml)',    N'Nước đóng chai',     12000, N'Chai'),
 (N'Trà chanh (chai 455ml)',            N'Nước đóng chai',     10000, N'Chai'),
 (N'Nước tăng lực (chai 330ml)',        N'Nước đóng chai',     13000, N'Chai'),
 (N'Sữa đậu nành (chai 300ml)',         N'Nước đóng chai',     10000, N'Chai');
GO

-- Hình ảnh món ăn (file nằm trong src/main/webapp/assets/img/monan)
UPDATE MonAn SET HinhAnh = 'assets/img/monan/kho-ga-la-chanh-hu.jpg' WHERE TenMon = N'Khô gà lá chanh (hũ 200g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/kho-ga-la-chanh-tui.jpg' WHERE TenMon = N'Khô gà lá chanh (túi 100g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/kho-ga-cay-hu.jpg' WHERE TenMon = N'Khô gà cay (hũ 200g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/kho-ga-bo-toi.jpg' WHERE TenMon = N'Khô gà bơ tỏi (hũ 200g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/kho-ga-xe-soi-mat-ong.jpg' WHERE TenMon = N'Khô gà xé sợi mật ong (túi 100g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/chan-ga-sa-tac.jpg' WHERE TenMon = N'Chân gà sả tắc (hộp 300g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/chan-ga-cay-tu-xuyen.jpg' WHERE TenMon = N'Chân gà cay Tứ Xuyên (túi 100g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/chan-ga-rut-xuong-ngam-sa.jpg' WHERE TenMon = N'Chân gà rút xương ngâm sả (hộp)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/mang-ot-hu.jpg' WHERE TenMon = N'Măng ớt (hũ 300g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/mang-cay-an-lien.jpg' WHERE TenMon = N'Măng cay ăn liền (túi 100g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/mang-chua-ngam-toi-ot.jpg' WHERE TenMon = N'Măng chua ngâm tỏi ớt (hũ 500g)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/sandwich-trung.jpg' WHERE TenMon = N'Bánh mì sandwich trứng';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/sandwich-ga.jpg' WHERE TenMon = N'Bánh mì sandwich gà';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/sandwich-thit-nguoi-pho-mai.jpg' WHERE TenMon = N'Bánh mì sandwich thịt nguội phô mai';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/banh-bong-lan-kem.jpg' WHERE TenMon = N'Bánh bông lan kem (gói)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/banh-su-kem.jpg' WHERE TenMon = N'Bánh su kem (hộp 6 cái)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/croissant-bo.jpg' WHERE TenMon = N'Bánh croissant bơ (gói)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/banh-bao-thit-trung-cut.jpg' WHERE TenMon = N'Bánh bao nhân thịt trứng cút';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/banh-bao-xa-xiu.jpg' WHERE TenMon = N'Bánh bao xá xíu';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/banh-bao-kim-sa.jpg' WHERE TenMon = N'Bánh bao kim sa (gói 2 cái)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/banh-bao-chay-dau-xanh.jpg' WHERE TenMon = N'Bánh bao chay nhân đậu xanh';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/nuoc-suoi-500ml.jpg' WHERE TenMon = N'Nước suối (chai 500ml)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/coca-cola-390ml.jpg' WHERE TenMon = N'Coca-Cola (chai 390ml)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/pepsi-390ml.jpg' WHERE TenMon = N'Pepsi (chai 390ml)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/tra-xanh-khong-do-455ml.jpg' WHERE TenMon = N'Trà xanh không độ (chai 455ml)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/tra-chanh-455ml.jpg' WHERE TenMon = N'Trà chanh (chai 455ml)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/nuoc-tang-luc-330ml.jpg' WHERE TenMon = N'Nước tăng lực (chai 330ml)';
UPDATE MonAn SET HinhAnh = 'assets/img/monan/sua-dau-nanh-300ml.jpg' WHERE TenMon = N'Sữa đậu nành (chai 300ml)';
GO

-- Phiếu nhập mẫu (Admin UserId = 1)
INSERT INTO PhieuNhap (UserId, NhaCungCap, NgayNhap, GhiChu) VALUES
 (1, N'Cơ sở Khô gà Ba Miền',        '20261101', N'Nhập khô gà và đồ đóng gói'),
 (1, N'Công ty Bánh Tươi Mỗi Ngày',  '20261102', N'Nhập bánh mì, bánh ngọt, bánh bao'),
 (1, N'Đại lý nước giải khát Minh An','20261102', N'Nhập nước đóng chai');

INSERT INTO ChiTietPhieuNhap (MaPN, MaMon, SoLuong, GiaNhap, HanSuDung) VALUES
 (1, 1, 30, 45000, '2027-02-01'), (1, 3, 30, 45000, '2027-02-01'), (1, 4, 20, 50000, '2027-02-01'),
 (1, 6, 25, 38000, '2026-12-01'), (1, 9, 40, 20000, '2027-01-15'),
 (2, 12, 30, 15000, '2026-11-05'), (2, 13, 30, 17000, '2026-11-05'), (2, 16, 20, 20000, '2026-11-09'),
 (2, 18, 50, 12000, '2026-11-20'), (2, 19, 50, 13000, '2026-11-20'),
 (3, 22, 200, 4000, '2027-11-01'), (3, 23, 120, 8000, '2027-05-01'), (3, 25, 120, 8000, '2027-05-01'),
 (3, 27, 60, 9000, '2027-08-01');

-- Cập nhật tổng tiền phiếu nhập
UPDATE PhieuNhap SET TongTien = (SELECT SUM(SoLuong * GiaNhap) FROM ChiTietPhieuNhap c WHERE c.MaPN = PhieuNhap.MaPN);
GO

-- Hóa đơn mẫu (để trang Doanh thu và trang Chuẩn bị đơn có dữ liệu)
-- HD 1-5: đã thanh toán; HD 6: đã hủy; HD 7-8: hôm nay, đang chờ chuẩn bị
INSERT INTO HoaDon (UserId, SoBan, NgayTao, NgayThanhToan, TrangThaiHD) VALUES
 (2, N'Bàn 1', '2026-11-03T10:15:00', '2026-11-03T10:30:00', N'Đã thanh toán'),
 (4, NULL,     '2026-11-05T11:20:00', '2026-11-05T11:22:00', N'Đã thanh toán'),
 (2, N'Bàn 3', '2026-11-08T09:40:00', '2026-11-08T10:05:00', N'Đã thanh toán'),
 (4, N'Bàn 2', '2026-11-12T15:10:00', '2026-11-12T15:40:00', N'Đã thanh toán'),
 (2, NULL,     '2026-11-15T12:05:00', '2026-11-15T12:07:00', N'Đã thanh toán'),
 (2, N'Bàn 4', '2026-11-16T18:30:00', NULL,               N'Đã hủy'),
 (4, N'Bàn 5', GETDATE(),          NULL,               N'Chưa thanh toán'),
 (2, NULL,     GETDATE(),          NULL,               N'Chưa thanh toán');

INSERT INTO ChiTietHoaDon (MaHD, MaMon, SoLuong, DonGia, GhiChu, TrangThaiMon) VALUES
 (1, 1, 1, 65000, NULL, N'Đã xong'), (1, 22, 2, 7000, NULL, N'Đã xong'),
 (2, 18, 2, 18000, N'Hâm nóng', N'Đã xong'), (2, 23, 1, 12000, NULL, N'Đã xong'),
 (3, 6, 1, 55000, NULL, N'Đã xong'), (3, 9, 1, 30000, NULL, N'Đã xong'), (3, 25, 2, 12000, N'Thêm đá', N'Đã xong'),
 (4, 19, 3, 20000, N'Hâm nóng', N'Đã xong'), (4, 27, 3, 13000, NULL, N'Đã xong'),
 (5, 4, 1, 70000, NULL, N'Đã xong'), (5, 13, 1, 25000, N'Nướng giòn', N'Đã xong'), (5, 22, 1, 7000, NULL, N'Đã xong'),
 (6, 3, 1, 65000, NULL, N'Chờ chuẩn bị'),
 (7, 1, 1, 65000, NULL, N'Chờ chuẩn bị'), (7, 19, 2, 20000, N'Hâm nóng', N'Chờ chuẩn bị'),
 (7, 13, 1, 25000, N'Nướng giòn', N'Chờ chuẩn bị'), (7, 25, 2, 12000, N'Thêm đá', N'Chờ chuẩn bị'),
 (8, 6, 1, 55000, NULL, N'Đang chuẩn bị'), (8, 9, 1, 30000, NULL, N'Đã xong'), (8, 23, 2, 12000, N'Thêm túi', N'Chờ chuẩn bị');

-- Tổng tiền hóa đơn = tổng chi tiết
UPDATE HoaDon SET TongTien = (SELECT SUM(SoLuong * DonGia) FROM ChiTietHoaDon c WHERE c.MaHD = HoaDon.MaHD);

-- Tồn kho = tổng nhập - tổng bán (không tính hóa đơn đã hủy)
UPDATE MonAn SET SoLuongTon =
    ISNULL((SELECT SUM(SoLuong) FROM ChiTietPhieuNhap c WHERE c.MaMon = MonAn.MaMon), 0)
  - ISNULL((SELECT SUM(ct.SoLuong) FROM ChiTietHoaDon ct JOIN HoaDon h ON ct.MaHD = h.MaHD
            WHERE ct.MaMon = MonAn.MaMon AND h.TrangThaiHD <> N'Đã hủy'), 0);
GO


-- Truy vấn mẫu cho "Quản lý doanh thu": doanh thu theo ngày
-- (Lợi nhuận = doanh thu bán - tiền nhập hàng, lấy từ PhieuNhap)
-- SELECT CAST(NgayThanhToan AS DATE) AS Ngay, SUM(TongTien) AS DoanhThu
-- FROM HoaDon WHERE TrangThaiHD = N'Đã thanh toán'
-- GROUP BY CAST(NgayThanhToan AS DATE) ORDER BY Ngay;
