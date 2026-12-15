-- Chạy file này trong SSMS để gắn hình ảnh cho 28 món (không xóa dữ liệu khác)
USE QuanLyQuanAn;
GO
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

-- Kiểm tra: phải ra 28 món có hình ảnh
SELECT COUNT(*) AS SoMonCoHinh FROM MonAn WHERE HinhAnh IS NOT NULL;
