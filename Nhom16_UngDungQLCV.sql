
-- ====================================================================================================
-- TẠO CSDL MỚI: ỨNG DỤNG QUẢN LÝ CÔNG VIỆC SINH VIÊN - NHÓM 16
-- ====================================================================================================
-- SQL Server 2017 trở lên, chạy bằng SSMS. Tạo database mới, không xóa database có sẵn.
-- File dùng GO để phân tách batch, không dùng dấu chấm phẩy.
-- Dữ liệu lớp, môn học, giảng viên lấy từ 6 ảnh TKB.
-- Các ID nội bộ, tài khoản, công việc, thông báo và ngày tháng demo không phải dữ liệu chính thức.
-- Không có ngày giờ/phòng học trong ảnh nên LichHoc để trống.
-- Không tạo đánh giá giả cho giảng viên. DanhGia và GopY để trống.
-- Chạy lần đầu trên database chưa tồn tại. Không chạy lại toàn bộ trên database đang dùng.
USE master
GO

CREATE DATABASE Nhom16_UngDungQLCV
GO

USE Nhom16_UngDungQLCV
GO


-- ====================================================================================================
-- PHẦN I - TẠO 15 BẢNG

        -- I.1. NHÓM TÀI KHOẢN & PHÂN QUYỀN (2 BẢNG)
-- ====================================================================================================
-- 1. Vai trò
CREATE TABLE VaiTro
(
    MaVaiTro VARCHAR(20) NOT NULL PRIMARY KEY,              -- Mã vai trò
    TenVaiTro NVARCHAR(50) NOT NULL,                        -- Tên vai trò hiển thị
    MoTa NVARCHAR(255) NULL                                 -- Mô tả
)
GO

-- 2. Tài khoản
CREATE TABLE TaiKhoan
(
    MaTaiKhoan INT IDENTITY(1,1) NOT NULL PRIMARY KEY,      -- Mã tài khoản
    MaVaiTro VARCHAR(20) NOT NULL,                          -- Vai trò Sinh viên hoặc Admin
    HoTen NVARCHAR(100) NOT NULL,                           -- Họ tên
    Email NVARCHAR(254) NOT NULL,                           -- Email đăng nhập
    MSSV VARCHAR(20) NULL,                                  -- Mã sinh viên nếu có
    MatKhauHash NVARCHAR(255) NULL,                         -- Chuỗi băm do backend tạo, NULL cho tài khoản demo chưa xác thực
    HoatDong BIT NOT NULL,                                  -- 1 hoạt động, 0 đã khóa
    NgayTao DATETIME2(0) NOT NULL                           -- Thời điểm tạo
)
GO


-- ====================================================================================================
-- PHẦN I - TẠO 15 BẢNG

        -- I.2. NHÓM HỌC KỲ, MÔN HỌC & LỊCH HỌC (6 BẢNG)
-- ====================================================================================================
-- 3. Học kỳ
CREATE TABLE HocKy
(
    MaHocKy VARCHAR(10) NOT NULL PRIMARY KEY,               -- Mã tiền tố lớp lấy từ ảnh
    TenHocKy NVARCHAR(100) NOT NULL,                        -- Tên nhóm học kỳ theo thứ tự ảnh
    ThuTu TINYINT NOT NULL                                  -- Thứ tự học kỳ trong bộ dữ liệu
)
GO

-- 4. Giảng viên
CREATE TABLE GiangVien
(
    MaGV VARCHAR(20) NOT NULL PRIMARY KEY,                  -- Mã nội bộ tự sinh
    HoTen NVARCHAR(100) NOT NULL                            -- Tên giảng viên từ ảnh
)
GO

-- 5. Môn học
CREATE TABLE MonHoc
(
    MaMonHoc VARCHAR(20) NOT NULL PRIMARY KEY,              -- Mã nội bộ tự sinh, không phải mã môn chính thức
    TenMonHoc NVARCHAR(150) NOT NULL,                       -- Tên môn học, giữ riêng các học phần TH
    GhiChu NVARCHAR(500) NULL                               -- Ghi chú chung
)
GO

-- 6. Lớp học phần
CREATE TABLE LopHocPhan
(
    MaLop VARCHAR(30) NOT NULL PRIMARY KEY,                 -- Mã lớp đúng theo ảnh
    MaMonHoc VARCHAR(20) NOT NULL,                          -- Môn học
    MaGV VARCHAR(20) NULL,                                  -- Giảng viên phụ trách, có thể chưa biết khi thêm môn
    MaHocKy VARCHAR(10) NULL                                -- Học kỳ, có thể chưa biết khi thêm môn
)
GO

-- 7. Đăng ký học
CREATE TABLE DangKyHoc
(
    MaDangKy INT IDENTITY(1,1) NOT NULL PRIMARY KEY,        -- ID môn học của từng tài khoản trong app
    MaTaiKhoan INT NOT NULL,                                -- Tài khoản sinh viên
    MaLop VARCHAR(30) NOT NULL,                             -- Lớp học phần đăng ký
    GhiChu NVARCHAR(500) NULL                               -- Ghi chú cá nhân
)
GO

-- 8. Lịch học chi tiết
CREATE TABLE LichHoc
(
    MaLich INT IDENTITY(1,1) NOT NULL PRIMARY KEY,          -- Mã buổi học theo tuần
    MaLop VARCHAR(30) NOT NULL,                             -- Lớp học phần
    Thu TINYINT NOT NULL,                                   -- 2 đến 8 tương ứng thứ Hai đến Chủ nhật
    GioBatDau TIME(0) NOT NULL,                             -- Giờ bắt đầu
    GioKetThuc TIME(0) NOT NULL,                            -- Giờ kết thúc
    PhongHoc NVARCHAR(50) NULL,                             -- Phòng học
    TuNgay DATE NULL,                                       -- Ngày bắt đầu áp dụng
    DenNgay DATE NULL                                       -- Ngày kết thúc áp dụng
)
GO


-- ====================================================================================================
-- PHẦN I - TẠO 15 BẢNG

        -- I.3. NHÓM CÔNG VIỆC & ĐÁNH GIÁ (2 BẢNG)
-- ====================================================================================================
-- 9. Công việc
CREATE TABLE CongViec
(
    MaCongViec INT IDENTITY(1,1) NOT NULL PRIMARY KEY,      -- Mã công việc
    MaDangKy INT NOT NULL,                                  -- Môn học của sinh viên, xác định luôn chủ sở hữu
    TieuDe NVARCHAR(200) NOT NULL,                          -- Tên công việc
    Deadline DATE NOT NULL,                                 -- Hạn hoàn thành theo định dạng ISO khi xuất JSON
    MucUuTien NVARCHAR(20) NOT NULL,                        -- Cao / Vừa / Thấp
    TrangThai NVARCHAR(30) NOT NULL,                        -- Chưa hoàn thành / Đang thực hiện / Hoàn thành
    MoTa NVARCHAR(1000) NULL,                               -- Nội dung công việc
    SoGioUocTinh INT NOT NULL,                              -- Số giờ dự kiến cho Radar tải học tập
    NgayTao DATETIME2(0) NOT NULL,                          -- Ngày tạo
    NgayHoanThanh DATETIME2(0) NULL                         -- Thời điểm hoàn thành nếu được ghi nhận
)
GO

-- 10. Đánh giá môn học và giảng viên
CREATE TABLE DanhGia
(
    MaDanhGia INT IDENTITY(1,1) NOT NULL PRIMARY KEY,       -- Mã đánh giá
    MaDangKy INT NOT NULL,                                  -- Môn học được đăng ký, giảng viên lấy qua lớp học phần
    LoaiDanhGia NVARCHAR(20) NOT NULL,                      -- Môn học / Giảng viên
    SoSao TINYINT NOT NULL,                                 -- Từ 1 đến 5 sao
    NhanXet NVARCHAR(500) NULL,                             -- Các nhận xét nhanh, lưu theo mô hình tags hiện có
    AnDanh BIT NOT NULL,                                    -- Ẩn danh khi hiển thị đánh giá
    NgayDanhGia DATETIME2(0) NOT NULL                       -- Ngày đánh giá
)
GO


-- ====================================================================================================
-- PHẦN I - TẠO 15 BẢNG

        -- I.4. NHÓM THÔNG BÁO, CÀI ĐẶT & GÓP Ý (5 BẢNG)
-- ====================================================================================================
-- 11. Thông báo
CREATE TABLE ThongBao
(
    MaThongBao INT IDENTITY(1,1) NOT NULL PRIMARY KEY,      -- Mã thông báo
    MaNguoiGui INT NULL,                                    -- Tài khoản gửi, NULL nếu thông báo tự động
    TieuDe NVARCHAR(200) NOT NULL,                          -- Tiêu đề
    NoiDung NVARCHAR(1000) NOT NULL,                        -- Nội dung
    NgayTao DATETIME2(0) NOT NULL                           -- Ngày tạo
)
GO

-- 12. Chi tiết thông báo
CREATE TABLE CTThongBao
(
    MaThongBao INT NOT NULL,                                -- Mã thông báo
    MaTaiKhoan INT NOT NULL,                                -- Tài khoản nhận
    DaDoc BIT NOT NULL,                                     -- Trạng thái đọc riêng của từng người
    PRIMARY KEY (MaThongBao, MaTaiKhoan)
)
GO

-- 13. Cài đặt cá nhân
CREATE TABLE CaiDat
(
    MaTaiKhoan INT NOT NULL PRIMARY KEY,                    -- Mỗi tài khoản có một bản cài đặt
    MucTieuTuan INT NOT NULL,                               -- Số công việc mục tiêu mỗi tuần
    GiaoDien NVARCHAR(20) NOT NULL,                         -- Chế độ giao diện
    NgonNgu NVARCHAR(30) NOT NULL,                          -- Ngôn ngữ ưu tiên
    DinhDangNgay VARCHAR(20) NOT NULL,                      -- Định dạng ngày hiển thị
    ThoiGianNhac NVARCHAR(30) NOT NULL,                     -- Thời điểm nhắc deadline
    NhacDeadline BIT NOT NULL,                              -- Bật nhắc deadline
    SapDenHan BIT NOT NULL,                                 -- Bật nhắc sắp đến hạn
    QuaHan BIT NOT NULL,                                    -- Bật nhắc quá hạn
    HoanThanhCongViec BIT NOT NULL,                         -- Bật thông báo hoàn thành
    AnDanhDanhGia BIT NOT NULL,                             -- Mặc định đánh giá ẩn danh
    HienHoSo BIT NOT NULL,                                  -- Hiển thị hồ sơ
    ChoPhepThongKe BIT NOT NULL                             -- Cho phép thống kê cá nhân
)
GO

-- 14. Cài đặt Admin
CREATE TABLE CaiDatHeThong
(
    MaCaiDat TINYINT NOT NULL PRIMARY KEY,                  -- Chỉ có một cấu hình hệ thống
    ThongBaoHeThong BIT NOT NULL,                           -- Bật thông báo hệ thống
    ChoPhepDoiQuyen BIT NOT NULL,                           -- Cho phép đổi quyền
    XacNhanKhoaTaiKhoan BIT NOT NULL                        -- Yêu cầu xác nhận khi khóa tài khoản
)
GO

-- 15. Góp ý
CREATE TABLE GopY
(
    MaGopY INT IDENTITY(1,1) NOT NULL PRIMARY KEY,          -- Mã góp ý
    MaTaiKhoan INT NOT NULL,                                -- Tài khoản gửi
    NoiDung NVARCHAR(1000) NOT NULL,                        -- Nội dung góp ý
    NgayGui DATETIME2(0) NOT NULL                           -- Thời điểm gửi
)
GO


-- ====================================================================================================
-- PHẦN II - BỔ SUNG RÀNG BUỘC

        -- II.1. RÀNG BUỘC UNIQUE
-- ====================================================================================================
-- 1. VaiTro.TenVaiTro
ALTER TABLE VaiTro
    ADD CONSTRAINT UQ_VaiTro_TenVaiTro UNIQUE (TenVaiTro)
GO

-- 2. TaiKhoan.Email
ALTER TABLE TaiKhoan
    ADD CONSTRAINT UQ_TaiKhoan_Email UNIQUE (Email)
GO

-- 3. HocKy.ThuTu
ALTER TABLE HocKy
    ADD CONSTRAINT UQ_HocKy_ThuTu UNIQUE (ThuTu)
GO

-- 4. DangKyHoc.MaTaiKhoan, MaLop
ALTER TABLE DangKyHoc
    ADD CONSTRAINT UQ_DangKyHoc_MaTaiKhoan_MaLop UNIQUE (MaTaiKhoan, MaLop)
GO

-- 5. LichHoc.MaLop, Thu, GioBatDau, TuNgay
ALTER TABLE LichHoc
    ADD CONSTRAINT UQ_LichHoc_MaLop_Thu_GioBatDau_TuNgay UNIQUE (MaLop, Thu, GioBatDau, TuNgay)
GO

CREATE UNIQUE INDEX UQ_TaiKhoan_MSSV ON TaiKhoan(MSSV)
    WHERE MSSV IS NOT NULL
GO


-- ====================================================================================================
-- PHẦN II - BỔ SUNG RÀNG BUỘC

        -- II.2. RÀNG BUỘC KHOÁ NGOẠI
-- ====================================================================================================
-- 1. TaiKhoan.MaVaiTro
ALTER TABLE TaiKhoan
    ADD CONSTRAINT FK_TaiKhoan_MaVaiTro
        FOREIGN KEY (MaVaiTro) REFERENCES VaiTro(MaVaiTro)
GO

-- 2. LopHocPhan.MaMonHoc
ALTER TABLE LopHocPhan
    ADD CONSTRAINT FK_LopHocPhan_MaMonHoc
        FOREIGN KEY (MaMonHoc) REFERENCES MonHoc(MaMonHoc)
GO

-- 3. LopHocPhan.MaGV
ALTER TABLE LopHocPhan
    ADD CONSTRAINT FK_LopHocPhan_MaGV
        FOREIGN KEY (MaGV) REFERENCES GiangVien(MaGV)
GO

-- 4. LopHocPhan.MaHocKy
ALTER TABLE LopHocPhan
    ADD CONSTRAINT FK_LopHocPhan_MaHocKy
        FOREIGN KEY (MaHocKy) REFERENCES HocKy(MaHocKy)
GO

-- 5. DangKyHoc.MaTaiKhoan
ALTER TABLE DangKyHoc
    ADD CONSTRAINT FK_DangKyHoc_MaTaiKhoan
        FOREIGN KEY (MaTaiKhoan) REFERENCES TaiKhoan(MaTaiKhoan)
GO

-- 6. DangKyHoc.MaLop
ALTER TABLE DangKyHoc
    ADD CONSTRAINT FK_DangKyHoc_MaLop
        FOREIGN KEY (MaLop) REFERENCES LopHocPhan(MaLop)
GO

-- 7. LichHoc.MaLop
ALTER TABLE LichHoc
    ADD CONSTRAINT FK_LichHoc_MaLop
        FOREIGN KEY (MaLop) REFERENCES LopHocPhan(MaLop)
GO

-- 8. CongViec.MaDangKy
ALTER TABLE CongViec
    ADD CONSTRAINT FK_CongViec_MaDangKy
        FOREIGN KEY (MaDangKy) REFERENCES DangKyHoc(MaDangKy)
GO

-- 9. DanhGia.MaDangKy
ALTER TABLE DanhGia
    ADD CONSTRAINT FK_DanhGia_MaDangKy
        FOREIGN KEY (MaDangKy) REFERENCES DangKyHoc(MaDangKy)
GO

-- 10. ThongBao.MaNguoiGui
ALTER TABLE ThongBao
    ADD CONSTRAINT FK_ThongBao_MaNguoiGui
        FOREIGN KEY (MaNguoiGui) REFERENCES TaiKhoan(MaTaiKhoan)
GO

-- 11. CTThongBao.MaThongBao
ALTER TABLE CTThongBao
    ADD CONSTRAINT FK_CTThongBao_MaThongBao
        FOREIGN KEY (MaThongBao) REFERENCES ThongBao(MaThongBao)
GO

-- 12. CTThongBao.MaTaiKhoan
ALTER TABLE CTThongBao
    ADD CONSTRAINT FK_CTThongBao_MaTaiKhoan
        FOREIGN KEY (MaTaiKhoan) REFERENCES TaiKhoan(MaTaiKhoan)
GO

-- 13. CaiDat.MaTaiKhoan
ALTER TABLE CaiDat
    ADD CONSTRAINT FK_CaiDat_MaTaiKhoan
        FOREIGN KEY (MaTaiKhoan) REFERENCES TaiKhoan(MaTaiKhoan)
GO

-- 14. GopY.MaTaiKhoan
ALTER TABLE GopY
    ADD CONSTRAINT FK_GopY_MaTaiKhoan
        FOREIGN KEY (MaTaiKhoan) REFERENCES TaiKhoan(MaTaiKhoan)
GO


-- ====================================================================================================
-- PHẦN II - BỔ SUNG RÀNG BUỘC

        -- II.3. RÀNG BUỘC CHECK
-- ====================================================================================================
-- 1. TaiKhoan.HoTen
ALTER TABLE TaiKhoan
    ADD CONSTRAINT CK_TaiKhoan_HoTen CHECK (LEN(LTRIM(RTRIM(HoTen))) > 0)
GO

-- 2. HocKy.ThuTu
ALTER TABLE HocKy
    ADD CONSTRAINT CK_HocKy_ThuTu CHECK (ThuTu > 0)
GO

-- 3. LichHoc.Thu
ALTER TABLE LichHoc
    ADD CONSTRAINT CK_LichHoc_Thu CHECK (Thu BETWEEN 2 AND 8)
GO

-- 4. LichHoc.Gio
ALTER TABLE LichHoc
    ADD CONSTRAINT CK_LichHoc_Gio CHECK (GioKetThuc > GioBatDau)
GO

-- 5. LichHoc.Ngay
ALTER TABLE LichHoc
    ADD CONSTRAINT CK_LichHoc_Ngay CHECK (TuNgay IS NULL OR DenNgay IS NULL OR DenNgay >= TuNgay)
GO

-- 6. CongViec.TieuDe
ALTER TABLE CongViec
    ADD CONSTRAINT CK_CongViec_TieuDe CHECK (LEN(LTRIM(RTRIM(TieuDe))) > 0)
GO

-- 7. CongViec.MucUuTien
ALTER TABLE CongViec
    ADD CONSTRAINT CK_CongViec_MucUuTien CHECK (MucUuTien IN (N'Cao', N'Vừa', N'Thấp'))
GO

-- 8. CongViec.TrangThai
ALTER TABLE CongViec
    ADD CONSTRAINT CK_CongViec_TrangThai CHECK (TrangThai IN (N'Chưa hoàn thành', N'Đang thực hiện', N'Hoàn thành'))
GO

-- 9. CongViec.SoGioUocTinh
ALTER TABLE CongViec
    ADD CONSTRAINT CK_CongViec_SoGioUocTinh CHECK (SoGioUocTinh > 0)
GO

-- 10. CongViec.NgayHoanThanh
ALTER TABLE CongViec
    ADD CONSTRAINT CK_CongViec_NgayHoanThanh CHECK (NgayHoanThanh IS NULL OR TrangThai = N'Hoàn thành')
GO

-- 11. DanhGia.LoaiDanhGia
ALTER TABLE DanhGia
    ADD CONSTRAINT CK_DanhGia_LoaiDanhGia CHECK (LoaiDanhGia IN (N'Môn học', N'Giảng viên'))
GO

-- 12. DanhGia.SoSao
ALTER TABLE DanhGia
    ADD CONSTRAINT CK_DanhGia_SoSao CHECK (SoSao BETWEEN 1 AND 5)
GO

-- 13. CaiDat.MucTieuTuan
ALTER TABLE CaiDat
    ADD CONSTRAINT CK_CaiDat_MucTieuTuan CHECK (MucTieuTuan BETWEEN 1 AND 100)
GO

-- 14. CaiDatHeThong.MaCaiDat
ALTER TABLE CaiDatHeThong
    ADD CONSTRAINT CK_CaiDatHeThong_MaCaiDat CHECK (MaCaiDat = 1)
GO

-- 15. GopY.NoiDung
ALTER TABLE GopY
    ADD CONSTRAINT CK_GopY_NoiDung CHECK (LEN(LTRIM(RTRIM(NoiDung))) > 0)
GO


-- ====================================================================================================
-- PHẦN II - BỔ SUNG RÀNG BUỘC

        -- II.4. RÀNG BUỘC DEFAULT
-- ====================================================================================================
ALTER TABLE TaiKhoan
    ADD CONSTRAINT DF_TaiKhoan_HoatDong DEFAULT (1) FOR HoatDong
GO

ALTER TABLE TaiKhoan
    ADD CONSTRAINT DF_TaiKhoan_NgayTao DEFAULT (SYSDATETIME()) FOR NgayTao
GO

ALTER TABLE CongViec
    ADD CONSTRAINT DF_CongViec_TrangThai DEFAULT (N'Chưa hoàn thành') FOR TrangThai
GO

ALTER TABLE CongViec
    ADD CONSTRAINT DF_CongViec_SoGioUocTinh DEFAULT (1) FOR SoGioUocTinh
GO

ALTER TABLE CongViec
    ADD CONSTRAINT DF_CongViec_NgayTao DEFAULT (SYSDATETIME()) FOR NgayTao
GO

ALTER TABLE DanhGia
    ADD CONSTRAINT DF_DanhGia_AnDanh DEFAULT (1) FOR AnDanh
GO

ALTER TABLE DanhGia
    ADD CONSTRAINT DF_DanhGia_NgayDanhGia DEFAULT (SYSDATETIME()) FOR NgayDanhGia
GO

ALTER TABLE ThongBao
    ADD CONSTRAINT DF_ThongBao_NgayTao DEFAULT (SYSDATETIME()) FOR NgayTao
GO

ALTER TABLE CTThongBao
    ADD CONSTRAINT DF_CTThongBao_DaDoc DEFAULT (0) FOR DaDoc
GO

ALTER TABLE GopY
    ADD CONSTRAINT DF_GopY_NgayGui DEFAULT (SYSDATETIME()) FOR NgayGui
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_MucTieuTuan DEFAULT (5) FOR MucTieuTuan
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_GiaoDien DEFAULT (N'Sáng') FOR GiaoDien
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_NgonNgu DEFAULT (N'Tiếng Việt') FOR NgonNgu
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_DinhDangNgay DEFAULT ('dd/MM/yyyy') FOR DinhDangNgay
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_ThoiGianNhac DEFAULT (N'Trước 2 giờ') FOR ThoiGianNhac
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_NhacDeadline DEFAULT (1) FOR NhacDeadline
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_SapDenHan DEFAULT (1) FOR SapDenHan
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_QuaHan DEFAULT (1) FOR QuaHan
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_HoanThanhCongViec DEFAULT (1) FOR HoanThanhCongViec
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_AnDanhDanhGia DEFAULT (1) FOR AnDanhDanhGia
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_HienHoSo DEFAULT (0) FOR HienHoSo
GO

ALTER TABLE CaiDat
    ADD CONSTRAINT DF_CaiDat_ChoPhepThongKe DEFAULT (1) FOR ChoPhepThongKe
GO

ALTER TABLE CaiDatHeThong
    ADD CONSTRAINT DF_CaiDatHeThong_ThongBaoHeThong DEFAULT (1) FOR ThongBaoHeThong
GO

ALTER TABLE CaiDatHeThong
    ADD CONSTRAINT DF_CaiDatHeThong_ChoPhepDoiQuyen DEFAULT (0) FOR ChoPhepDoiQuyen
GO

ALTER TABLE CaiDatHeThong
    ADD CONSTRAINT DF_CaiDatHeThong_XacNhanKhoaTaiKhoan DEFAULT (1) FOR XacNhanKhoaTaiKhoan
GO


-- ====================================================================================================
-- PHẦN III - THÊM DỮ LIỆU

        -- III.1. DỮ LIỆU DANH MỤC VÀ DỮ LIỆU DEMO
-- ====================================================================================================
-- Vai trò: 2 dòng
INSERT INTO VaiTro (MaVaiTro, TenVaiTro, MoTa)
VALUES
    ('SV', N'Sinh viên', N'Quản lý công việc học tập'),
    ('ADMIN', N'Admin', N'Quản trị người dùng và thông báo')
GO

-- Tài khoản: 4 dòng (dữ liệu demo)
SET IDENTITY_INSERT TaiKhoan ON
GO

INSERT INTO TaiKhoan (MaTaiKhoan, MaVaiTro, HoTen, Email, MSSV, MatKhauHash, HoatDong, NgayTao)
VALUES
    (1, 'SV', N'Nguyễn Thị Lan', N'lan@example.invalid', NULL, NULL, 1, '2026-12-12T08:00:00'),
    (2, 'SV', N'Sinh viên A', N'sv.a@example.invalid', NULL, NULL, 1, '2026-12-12T08:00:00'),
    (3, 'SV', N'Sinh viên B', N'sv.b@example.invalid', NULL, NULL, 1, '2026-12-12T08:00:00'),
    (4, 'ADMIN', N'Quản trị viên E', N'admin@example.invalid', NULL, NULL, 1, '2026-12-12T08:00:00')
GO

SET IDENTITY_INSERT TaiKhoan OFF
GO

-- Học kỳ: 6 dòng
INSERT INTO HocKy (MaHocKy, TenHocKy, ThuTu)
VALUES
    ('124', N'Học kỳ 1 (124)', 1),
    ('224', N'Học kỳ 2 (224)', 2),
    ('324', N'Học kỳ 3 (324)', 3),
    ('125', N'Học kỳ 4 (125)', 4),
    ('225', N'Học kỳ 5 (225)', 5),
    ('126', N'Học kỳ 6 (126)', 6)
GO

-- Giảng viên: 32 dòng
INSERT INTO GiangVien (MaGV, HoTen)
VALUES
    ('GV001', N'Nguyễn Thị Thuỳ Trang'),
    ('GV002', N'Trần Văn Trường'),
    ('GV003', N'Phan Trần Đức Minh'),
    ('GV004', N'Phan Quang Như Anh'),
    ('GV005', N'Hoàng Thị Mỹ Lệ'),
    ('GV006', N'Chế Viết Xuân'),
    ('GV007', N'Lương Văn Thọ'),
    ('GV008', N'Nguyễn Thị Lan Oanh'),
    ('GV009', N'Nguyễn Lê Hùng'),
    ('GV010', N'Nguyễn Văn Phát'),
    ('GV011', N'Lê Vũ'),
    ('GV012', N'Lê Thị Nhi'),
    ('GV013', N'Lê Văn Thao'),
    ('GV014', N'Lê Thị Phương Trang'),
    ('GV015', N'Vương Phương Hoa'),
    ('GV016', N'Đinh Văn Trọng'),
    ('GV017', N'Trần Đình Sơn'),
    ('GV018', N'Nguyễn Tấn Thuận'),
    ('GV019', N'Nguyễn Thị Hà Quyên'),
    ('GV020', N'Trần Bửu Dung'),
    ('GV021', N'Phạm Thị Trà My'),
    ('GV022', N'Trần Thị Túy Phượng'),
    ('GV023', N'Phan Thanh Tao'),
    ('GV024', N'Nguyễn Thị Thu Huyền'),
    ('GV025', N'Nguyễn Gia Huy'),
    ('GV026', N'Võ Thị Hương'),
    ('GV027', N'Nguyễn Ngọc Quỳnh Dung'),
    ('GV028', N'Ngô Lê Quân'),
    ('GV029', N'Huỳnh Nhật Nam'),
    ('GV030', N'Võ Trung Hùng'),
    ('GV031', N'Đỗ Phú Huy'),
    ('GV032', N'Lê Thị Thùy Linh')
GO

-- Môn học: 59 dòng
INSERT INTO MonHoc (MaMonHoc, TenMonHoc, GhiChu)
VALUES
    ('MH001', N'TH Lập trình cơ bản với C', NULL),
    ('MH002', N'Giáo dục thể chất I', NULL),
    ('MH003', N'Giải tích I', NULL),
    ('MH004', N'Đại số tuyến tính', NULL),
    ('MH005', N'Tin học cơ bản', NULL),
    ('MH006', N'Tiếng Anh A2.1', NULL),
    ('MH007', N'Nhập môn ngành CNTT', NULL),
    ('MH008', N'Lập trình cơ bản với C', NULL),
    ('MH009', N'Vật lý Cơ - Quang', NULL),
    ('MH010', N'Kỹ năng giao tiếp', NULL),
    ('MH011', N'TH Cơ sở dữ liệu I', NULL),
    ('MH012', N'Kỹ năng làm việc nhóm', NULL),
    ('MH013', N'Xác suất Thống kê', NULL),
    ('MH014', N'TH Mạng Máy tính', NULL),
    ('MH015', N'Cấu trúc dữ liệu & giải thuật', NULL),
    ('MH016', N'Cấu trúc máy tính', NULL),
    ('MH017', N'TH CTDL & giải thuật', NULL),
    ('MH018', N'Tiếng Anh A2.2', NULL),
    ('MH019', N'Cơ sở dữ liệu I', NULL),
    ('MH020', N'Mạng Máy tính', NULL),
    ('MH021', N'Triết học Mác-Lênin', NULL),
    ('MH022', N'Giáo dục thể chất II', NULL),
    ('MH023', N'Pháp luật đại cương', NULL),
    ('MH024', N'Kinh tế chính trị', NULL),
    ('MH025', N'Lịch sử Đảng Cộng sản Việt Nam', NULL),
    ('MH026', N'Toán rời rạc', NULL),
    ('MH027', N'Lập trình hướng đối tượng', NULL),
    ('MH028', N'Cơ sở dữ liệu II', NULL),
    ('MH029', N'TH Thiết kế Web', NULL),
    ('MH030', N'TH Lập trình HĐT', NULL),
    ('MH031', N'Tiếng Anh A2.3', NULL),
    ('MH032', N'TH Cơ sở dữ liệu II', NULL),
    ('MH033', N'Đồ họa máy tính', NULL),
    ('MH034', N'Chủ nghĩa xã hội khoa học', NULL),
    ('MH035', N'Giáo dục thể chất III', NULL),
    ('MH036', N'Kỹ Thuật Điện Tử', NULL),
    ('MH037', N'Thiết kế Web', NULL),
    ('MH038', N'Lập trình Java nâng cao', NULL),
    ('MH039', N'Bảo trì máy tính', NULL),
    ('MH040', N'TH Đồ họa máy tính', NULL),
    ('MH041', N'Phân tích thiết kế hướng đối tượng', NULL),
    ('MH042', N'Công nghệ mạng không dây', NULL),
    ('MH043', N'Giáo dục thể chất IV', NULL),
    ('MH044', N'Lý thuyết đồ thị', NULL),
    ('MH045', N'TH Lập trình trực quan', NULL),
    ('MH046', N'Lập trình trực quan', NULL),
    ('MH047', N'TH Lập trình Java nâng cao', NULL),
    ('MH048', N'TH Lập trình web nâng cao', NULL),
    ('MH049', N'Công Nghệ XML', NULL),
    ('MH050', N'Lập trình web nâng cao', NULL),
    ('MH051', N'Thiết kế giao diện người dùng', NULL),
    ('MH052', N'TH Công Nghệ XML', NULL),
    ('MH053', N'Công nghệ phần mềm', NULL),
    ('MH054', N'TH Quản trị Mạng', NULL),
    ('MH055', N'Quản trị Mạng', NULL),
    ('MH056', N'TH Lập trình trên ĐTDĐ', NULL),
    ('MH057', N'Lập trình trên ĐTDĐ', NULL),
    ('MH058', N'Vẽ kỹ thuật', NULL),
    ('MH059', N'Đồ họa ứng dụng', NULL)
GO

-- Lớp học phần: 59 dòng
INSERT INTO LopHocPhan (MaLop, MaMonHoc, MaGV, MaHocKy)
VALUES
    ('124TLTCBVC05', 'MH001', 'GV001', '124'),
    ('124GDTC124', 'MH002', 'GV002', '124'),
    ('124GT113', 'MH003', 'GV003', '124'),
    ('124DSTT16', 'MH004', 'GV004', '124'),
    ('124THCB08', 'MH005', 'GV005', '124'),
    ('124TAA2101', 'MH006', 'GV006', '124'),
    ('124NMNCNTT03', 'MH007', 'GV005', '124'),
    ('124LTCBVC03', 'MH008', 'GV005', '124'),
    ('124VLCQ03', 'MH009', 'GV007', '124'),
    ('124KNGT13', 'MH010', 'GV008', '124'),
    ('224TCSDLI01', 'MH011', 'GV001', '224'),
    ('224KNLVN13', 'MH012', 'GV008', '224'),
    ('224XSTK15', 'MH013', 'GV009', '224'),
    ('224TMMT02', 'MH014', 'GV010', '224'),
    ('224CTGT02', 'MH015', 'GV005', '224'),
    ('224CTMT02', 'MH016', 'GV011', '224'),
    ('224TC&GT04', 'MH017', 'GV001', '224'),
    ('224TAA2216', 'MH018', 'GV012', '224'),
    ('224CSDLI02', 'MH019', 'GV005', '224'),
    ('224MMT01', 'MH020', 'GV010', '224'),
    ('224THML07', 'MH021', 'GV013', '224'),
    ('224GDTC231', 'MH022', 'GV002', '224'),
    ('324PLDC01', 'MH023', 'GV014', '324'),
    ('324KTCT01', 'MH024', 'GV015', '324'),
    ('324LSDCSVN01', 'MH025', 'GV016', '324'),
    ('125TRR01', 'MH026', 'GV017', '125'),
    ('125LTHDT02', 'MH027', 'GV018', '125'),
    ('125CSDL202', 'MH028', 'GV019', '125'),
    ('125TTKW03', 'MH029', 'GV020', '125'),
    ('125THLTHDT03', 'MH030', 'GV021', '125'),
    ('125TAA2311', 'MH031', 'GV022', '125'),
    ('125TCSDL203', 'MH032', 'GV021', '125'),
    ('125DHPC01', 'MH033', 'GV023', '125'),
    ('125CNXHKH08', 'MH034', 'GV024', '125'),
    ('125GDTC308', 'MH035', 'GV025', '125'),
    ('125KTDT03', 'MH036', 'GV026', '125'),
    ('125TKW01', 'MH037', 'GV020', '125'),
    ('225LTJNC01', 'MH038', 'GV018', '225'),
    ('225BTMT01', 'MH039', 'GV011', '225'),
    ('225TDHMT02', 'MH040', 'GV021', '225'),
    ('225OOAD03', 'MH041', 'GV019', '225'),
    ('225CNMKD01', 'MH042', 'GV011', '225'),
    ('225GDTC412', 'MH043', 'GV027', '225'),
    ('225LTDT01', 'MH044', 'GV023', '225'),
    ('225TLTTQ06', 'MH045', 'GV001', '225'),
    ('225LTTQ03', 'MH046', 'GV005', '225'),
    ('225TLTJNC04', 'MH047', 'GV018', '225'),
    ('126TLTWNC01', 'MH048', 'GV018', '126'),
    ('126CNX02', 'MH049', 'GV028', '126'),
    ('126LTWNC01', 'MH050', 'GV018', '126'),
    ('126TKGDND01', 'MH051', 'GV019', '126'),
    ('126TCNX04', 'MH052', 'GV029', '126'),
    ('126CNPM01', 'MH053', 'GV030', '126'),
    ('126TQTM05', 'MH054', 'GV010', '126'),
    ('126QTM01', 'MH055', 'GV010', '126'),
    ('126TLTTD04', 'MH056', 'GV029', '126'),
    ('126LTTD02', 'MH057', 'GV031', '126'),
    ('126VKT04', 'MH058', 'GV032', '126'),
    ('126DHUD02', 'MH059', 'GV005', '126')
GO

-- Đăng ký học: 59 dòng (dữ liệu demo)
SET IDENTITY_INSERT DangKyHoc ON
GO

INSERT INTO DangKyHoc (MaDangKy, MaTaiKhoan, MaLop, GhiChu)
VALUES
    (1, 1, '124TLTCBVC05', N'Học kỳ 124'),
    (2, 1, '124GDTC124', N'Học kỳ 124'),
    (3, 1, '124GT113', N'Học kỳ 124'),
    (4, 1, '124DSTT16', N'Học kỳ 124'),
    (5, 1, '124THCB08', N'Học kỳ 124'),
    (6, 1, '124TAA2101', N'Học kỳ 124'),
    (7, 1, '124NMNCNTT03', N'Học kỳ 124'),
    (8, 1, '124LTCBVC03', N'Học kỳ 124'),
    (9, 1, '124VLCQ03', N'Học kỳ 124'),
    (10, 1, '124KNGT13', N'Học kỳ 124'),
    (11, 1, '224TCSDLI01', N'Học kỳ 224'),
    (12, 1, '224KNLVN13', N'Học kỳ 224'),
    (13, 1, '224XSTK15', N'Học kỳ 224'),
    (14, 1, '224TMMT02', N'Học kỳ 224'),
    (15, 1, '224CTGT02', N'Học kỳ 224'),
    (16, 1, '224CTMT02', N'Học kỳ 224'),
    (17, 1, '224TC&GT04', N'Học kỳ 224'),
    (18, 1, '224TAA2216', N'Học kỳ 224'),
    (19, 1, '224CSDLI02', N'Học kỳ 224'),
    (20, 1, '224MMT01', N'Học kỳ 224'),
    (21, 1, '224THML07', N'Học kỳ 224'),
    (22, 1, '224GDTC231', N'Học kỳ 224'),
    (23, 1, '324PLDC01', N'Học kỳ 324'),
    (24, 1, '324KTCT01', N'Học kỳ 324'),
    (25, 1, '324LSDCSVN01', N'Học kỳ 324'),
    (26, 1, '125TRR01', N'Học kỳ 125'),
    (27, 1, '125LTHDT02', N'Học kỳ 125'),
    (28, 1, '125CSDL202', N'Học kỳ 125'),
    (29, 1, '125TTKW03', N'Học kỳ 125'),
    (30, 1, '125THLTHDT03', N'Học kỳ 125'),
    (31, 1, '125TAA2311', N'Học kỳ 125'),
    (32, 1, '125TCSDL203', N'Học kỳ 125'),
    (33, 1, '125DHPC01', N'Học kỳ 125'),
    (34, 1, '125CNXHKH08', N'Học kỳ 125'),
    (35, 1, '125GDTC308', N'Học kỳ 125'),
    (36, 1, '125KTDT03', N'Học kỳ 125'),
    (37, 1, '125TKW01', N'Học kỳ 125'),
    (38, 1, '225LTJNC01', N'Học kỳ 225'),
    (39, 1, '225BTMT01', N'Học kỳ 225'),
    (40, 1, '225TDHMT02', N'Học kỳ 225'),
    (41, 1, '225OOAD03', N'Học kỳ 225'),
    (42, 1, '225CNMKD01', N'Học kỳ 225'),
    (43, 1, '225GDTC412', N'Học kỳ 225'),
    (44, 1, '225LTDT01', N'Học kỳ 225'),
    (45, 1, '225TLTTQ06', N'Học kỳ 225'),
    (46, 1, '225LTTQ03', N'Học kỳ 225'),
    (47, 1, '225TLTJNC04', N'Học kỳ 225'),
    (48, 1, '126TLTWNC01', N'Học kỳ 126'),
    (49, 1, '126CNX02', N'Học kỳ 126'),
    (50, 1, '126LTWNC01', N'Học kỳ 126'),
    (51, 1, '126TKGDND01', N'Học kỳ 126'),
    (52, 1, '126TCNX04', N'Học kỳ 126'),
    (53, 1, '126CNPM01', N'Học kỳ 126'),
    (54, 1, '126TQTM05', N'Học kỳ 126'),
    (55, 1, '126QTM01', N'Học kỳ 126'),
    (56, 1, '126TLTTD04', N'Học kỳ 126'),
    (57, 1, '126LTTD02', N'Học kỳ 126'),
    (58, 1, '126VKT04', N'Học kỳ 126'),
    (59, 1, '126DHUD02', N'Học kỳ 126')
GO

SET IDENTITY_INSERT DangKyHoc OFF
GO

-- Công việc: 8 dòng (dữ liệu demo)
SET IDENTITY_INSERT CongViec ON
GO

INSERT INTO CongViec (MaCongViec, MaDangKy, TieuDe, Deadline, MucUuTien, TrangThai, MoTa, SoGioUocTinh, NgayTao, NgayHoanThanh)
VALUES
    (1, 56, N'Nộp bài thực hành Android', '2026-12-14', N'Cao', N'Chưa hoàn thành', N'Hoàn thành bài thực hành và nộp đúng hạn', 3, '2026-12-05T08:00:00', NULL),
    (2, 28, N'Ôn tập cơ sở dữ liệu', '2026-12-16', N'Vừa', N'Đang thực hiện', N'Ôn các câu truy vấn SQL', 2, '2026-12-05T08:00:00', NULL),
    (3, 51, N'Thiết kế giao diện mới', '2026-12-17', N'Thấp', N'Chưa hoàn thành', N'Hoàn thiện Prototype Figma', 4, '2026-12-05T08:00:00', NULL),
    (4, 57, N'Bài tập Kotlin', '2026-12-09', N'Vừa', N'Hoàn thành', N'Thực hành lớp và Activity', 2, '2026-12-05T08:00:00', '2026-12-09T08:00:00'),
    (5, 56, N'Thiết kế giao diện XML', '2026-12-11', N'Thấp', N'Hoàn thành', N'Giao diện bằng XML', 1, '2026-12-05T08:00:00', '2026-12-11T08:00:00'),
    (6, 56, N'Thực hành Activity', '2026-12-13', N'Vừa', N'Đang thực hiện', N'Kiểm thử ứng dụng', 2, '2026-12-05T08:00:00', NULL),
    (7, 28, N'Mô hình ERD', '2026-12-15', N'Cao', N'Chưa hoàn thành', N'Vẽ mô hình cơ sở dữ liệu', 3, '2026-12-05T08:00:00', NULL),
    (8, 51, N'Wireframe môn học', '2026-12-08', N'Thấp', N'Hoàn thành', N'Phác thảo wireframe', 1, '2026-12-05T08:00:00', '2026-12-08T08:00:00')
GO

SET IDENTITY_INSERT CongViec OFF
GO

-- Thông báo: 3 dòng (dữ liệu demo)
SET IDENTITY_INSERT ThongBao ON
GO

INSERT INTO ThongBao (MaThongBao, MaNguoiGui, TieuDe, NoiDung, NgayTao)
VALUES
    (1, NULL, N'Sắp đến hạn nộp bài', N'[Demo] Bài tập Android sắp đến hạn nộp.', '2026-12-12T08:30:00'),
    (2, NULL, N'Hoàn thành công việc', N'[Demo] Bạn đã hoàn thành bài tập Kotlin.', '2026-12-12T07:15:00'),
    (3, 4, N'Nhắc nhở học tập', N'[Demo] Kiểm tra kế hoạch và deadline trong tuần.', '2026-12-11T08:00:00')
GO

SET IDENTITY_INSERT ThongBao OFF
GO

-- Chi tiết thông báo: 3 dòng (dữ liệu demo)
INSERT INTO CTThongBao (MaThongBao, MaTaiKhoan, DaDoc)
VALUES
    (1, 1, 0),
    (2, 1, 0),
    (3, 1, 0)
GO

-- Cài đặt cá nhân: 4 dòng (dữ liệu demo)
INSERT INTO CaiDat (MaTaiKhoan, MucTieuTuan, GiaoDien, NgonNgu, DinhDangNgay, ThoiGianNhac, NhacDeadline, SapDenHan, QuaHan, HoanThanhCongViec, AnDanhDanhGia, HienHoSo, ChoPhepThongKe)
VALUES
    (1, 5, N'Sáng', N'Tiếng Việt', 'dd/MM/yyyy', N'Trước 2 giờ', 1, 1, 1, 1, 1, 0, 1),
    (2, 5, N'Sáng', N'Tiếng Việt', 'dd/MM/yyyy', N'Trước 2 giờ', 1, 1, 1, 1, 1, 0, 1),
    (3, 5, N'Sáng', N'Tiếng Việt', 'dd/MM/yyyy', N'Trước 2 giờ', 1, 1, 1, 1, 1, 0, 1),
    (4, 5, N'Sáng', N'Tiếng Việt', 'dd/MM/yyyy', N'Trước 2 giờ', 1, 1, 1, 1, 1, 0, 1)
GO

-- Cài đặt Admin: 1 dòng (dữ liệu demo)
INSERT INTO CaiDatHeThong (MaCaiDat, ThongBaoHeThong, ChoPhepDoiQuyen, XacNhanKhoaTaiKhoan)
VALUES
    (1, 1, 0, 1)
GO

-- LichHoc, DanhGia, GopY chưa có dữ liệu được cung cấp. Không INSERT dữ liệu giả.

-- ====================================================================================================
-- PHẦN IV - CHỈ MỤC VÀ VIEW PHỤC VỤ ỨNG DỤNG
-- ====================================================================================================
CREATE INDEX IX_LopHocPhan_HocKy ON LopHocPhan(MaHocKy)
GO

CREATE INDEX IX_CongViec_DangKy_Deadline ON CongViec(MaDangKy, Deadline)
GO

CREATE INDEX IX_DanhGia_DangKy_Loai ON DanhGia(MaDangKy, LoaiDanhGia)
GO

CREATE INDEX IX_CTThongBao_TaiKhoan ON CTThongBao(MaTaiKhoan, DaDoc)
GO

CREATE VIEW vw_DanhSachMonHoc
AS
SELECT dk.MaDangKy, dk.MaTaiKhoan, l.MaLop, m.TenMonHoc,
       gv.HoTen AS TenGiangVien, l.MaHocKy, hk.TenHocKy, hk.ThuTu, dk.GhiChu
FROM DangKyHoc dk
JOIN LopHocPhan l ON l.MaLop = dk.MaLop
JOIN MonHoc m ON m.MaMonHoc = l.MaMonHoc
LEFT JOIN GiangVien gv ON gv.MaGV = l.MaGV
LEFT JOIN HocKy hk ON hk.MaHocKy = l.MaHocKy
GO

CREATE VIEW vw_TienDoMonHoc
AS
SELECT m.MaDangKy, m.MaTaiKhoan, m.MaLop, m.TenMonHoc,
       COUNT(cv.MaCongViec) AS TongCongViec,
       SUM(CASE WHEN cv.TrangThai = N'Hoàn thành' THEN 1 ELSE 0 END) AS DaHoanThanh,
       CAST(COALESCE(100.0 * SUM(CASE WHEN cv.TrangThai = N'Hoàn thành' THEN 1 ELSE 0 END)
            / NULLIF(COUNT(cv.MaCongViec), 0), 0) AS DECIMAL(5,2)) AS PhanTramHoanThanh
FROM vw_DanhSachMonHoc m
LEFT JOIN CongViec cv ON cv.MaDangKy = m.MaDangKy
GROUP BY m.MaDangKy, m.MaTaiKhoan, m.MaLop, m.TenMonHoc
GO

CREATE VIEW vw_RadarTaiHocTap
AS
SELECT dk.MaTaiKhoan, cv.Deadline AS Ngay,
       COUNT(*) AS TongCongViec, SUM(CAST(cv.SoGioUocTinh AS BIGINT)) AS TongGioUocTinh
FROM CongViec cv
JOIN DangKyHoc dk ON dk.MaDangKy = cv.MaDangKy
WHERE cv.TrangThai <> N'Hoàn thành'
GROUP BY dk.MaTaiKhoan, cv.Deadline
GO

CREATE VIEW vw_TongHopDanhGia
AS
SELECT l.MaLop, l.MaMonHoc, l.MaGV, dg.LoaiDanhGia,
       COUNT(*) AS SoLuotDanhGia, AVG(CAST(dg.SoSao AS DECIMAL(5,2))) AS DiemTrungBinh
FROM DanhGia dg
JOIN DangKyHoc dk ON dk.MaDangKy = dg.MaDangKy
JOIN LopHocPhan l ON l.MaLop = dk.MaLop
GROUP BY l.MaLop, l.MaMonHoc, l.MaGV, dg.LoaiDanhGia
GO


-- ====================================================================================================
-- PHẦN V - XUẤT JSON TƯƠNG THÍCH AppData.kt

        -- Dùng để nhập thủ công vào màn hình Dữ liệu & sao lưu của bản app demo
-- ====================================================================================================
CREATE PROCEDURE sp_XuatDuLieuApp
    @MaTaiKhoan INT
AS
BEGIN
    SET NOCOUNT ON

    IF NOT EXISTS (SELECT 1 FROM TaiKhoan WHERE MaTaiKhoan = @MaTaiKhoan AND MaVaiTro = 'SV')
    BEGIN
        RAISERROR (N'Không tìm thấy tài khoản sinh viên', 16, 1)
        RETURN
    END

    DECLARE @GopY NVARCHAR(MAX)
    SELECT @GopY = COALESCE(N'[' + STRING_AGG(CAST(N'"' + STRING_ESCAPE(NoiDung, 'json') + N'"' AS NVARCHAR(MAX)), N',')
                      WITHIN GROUP (ORDER BY MaGopY) + N']', N'[]')
    FROM GopY WHERE MaTaiKhoan = @MaTaiKhoan

    DECLARE @Json NVARCHAR(MAX)
    SET @Json = (
    SELECT tk.HoTen AS profileName, tk.Email AS profileEmail,
           COALESCE(cd.MucTieuTuan, 5) AS goalPerWeek,
           COALESCE(cd.GiaoDien, N'Sáng') AS themeMode,
           COALESCE(cd.NgonNgu, N'Tiếng Việt') AS preferredLanguage,
           COALESCE(cd.DinhDangNgay, 'dd/MM/yyyy') AS dateFormat,
           COALESCE(cd.ThoiGianNhac, N'Trước 2 giờ') AS reminderTime,
           JSON_QUERY((SELECT COALESCE(cd.NhacDeadline, CAST(1 AS BIT)) AS [Nhắc deadline],
                              COALESCE(cd.SapDenHan, CAST(1 AS BIT)) AS [Sắp đến hạn],
                              COALESCE(cd.QuaHan, CAST(1 AS BIT)) AS [Quá hạn],
                              COALESCE(cd.HoanThanhCongViec, CAST(1 AS BIT)) AS [Hoàn thành công việc],
                              COALESCE(cd.AnDanhDanhGia, CAST(1 AS BIT)) AS [Ẩn danh đánh giá],
                              COALESCE(cd.HienHoSo, CAST(0 AS BIT)) AS [Hiện thông tin hồ sơ],
                              COALESCE(cd.ChoPhepThongKe, CAST(1 AS BIT)) AS [Cho phép thống kê cá nhân],
                              COALESCE(ht.ThongBaoHeThong, CAST(1 AS BIT)) AS [Thông báo hệ thống],
                              COALESCE(ht.ChoPhepDoiQuyen, CAST(0 AS BIT)) AS [Cho phép đổi quyền],
                              COALESCE(ht.XacNhanKhoaTaiKhoan, CAST(1 AS BIT)) AS [Xác nhận khóa tài khoản]
                       FOR JSON PATH, WITHOUT_ARRAY_WRAPPER)) AS toggles,
           JSON_QUERY((SELECT m.MaDangKy AS id, m.MaLop AS code, m.TenMonHoc AS title,
                              COALESCE(m.TenGiangVien, N'') AS lecturer, COALESCE(m.GhiChu, N'') AS note
                       FROM vw_DanhSachMonHoc m WHERE m.MaTaiKhoan = @MaTaiKhoan
                       ORDER BY m.ThuTu, m.MaDangKy FOR JSON PATH)) AS subjects,
           JSON_QUERY((SELECT cv.MaCongViec AS id, cv.MaDangKy AS subjectId, cv.TieuDe AS title,
                              CONVERT(VARCHAR(10), cv.Deadline, 23) AS deadline, cv.MucUuTien AS priority,
                              cv.TrangThai AS status, COALESCE(cv.MoTa, N'') AS description, cv.SoGioUocTinh AS hours
                       FROM CongViec cv JOIN DangKyHoc dk ON dk.MaDangKy = cv.MaDangKy
                       WHERE dk.MaTaiKhoan = @MaTaiKhoan ORDER BY cv.MaCongViec FOR JSON PATH)) AS tasks,
           JSON_QUERY((SELECT tb.MaThongBao AS id, tb.TieuDe AS title, tb.NoiDung AS message,
                              CONVERT(VARCHAR(16), tb.NgayTao, 120) AS [timestamp], ct.DaDoc AS [read]
                       FROM ThongBao tb JOIN CTThongBao ct ON ct.MaThongBao = tb.MaThongBao
                       WHERE ct.MaTaiKhoan = @MaTaiKhoan ORDER BY tb.NgayTao DESC FOR JSON PATH)) AS notices,
           JSON_QUERY((SELECT u.MaTaiKhoan AS id, u.HoTen AS name, u.Email AS email,
                              vt.TenVaiTro AS role, u.HoatDong AS active
                       FROM TaiKhoan u JOIN VaiTro vt ON vt.MaVaiTro = u.MaVaiTro
                       ORDER BY u.MaTaiKhoan FOR JSON PATH)) AS users,
           JSON_QUERY((SELECT dg.MaDanhGia AS id, dg.MaDangKy AS subjectId, dg.LoaiDanhGia AS kind,
                              dg.SoSao AS stars, COALESCE(dg.NhanXet, N'') AS tags, dg.AnDanh AS anonymous
                       FROM DanhGia dg JOIN DangKyHoc dk ON dk.MaDangKy = dg.MaDangKy
                       WHERE dk.MaTaiKhoan = @MaTaiKhoan ORDER BY dg.MaDanhGia FOR JSON PATH)) AS ratings,
           JSON_QUERY(@GopY) AS feedback
    FROM TaiKhoan tk
    LEFT JOIN CaiDat cd ON cd.MaTaiKhoan = tk.MaTaiKhoan
    LEFT JOIN CaiDatHeThong ht ON ht.MaCaiDat = 1
    WHERE tk.MaTaiKhoan = @MaTaiKhoan
    FOR JSON PATH, WITHOUT_ARRAY_WRAPPER
    )

    SELECT @Json AS JsonData
END
GO


-- ====================================================================================================
-- PHẦN VI - TRUY VẤN KIỂM TRA DỮ LIỆU
-- ====================================================================================================
SELECT hk.MaHocKy, hk.TenHocKy, COUNT(l.MaLop) AS SoLopHocPhan
FROM HocKy hk LEFT JOIN LopHocPhan l ON l.MaHocKy = hk.MaHocKy
GROUP BY hk.MaHocKy, hk.TenHocKy, hk.ThuTu
ORDER BY hk.ThuTu
GO

SELECT * FROM vw_DanhSachMonHoc WHERE MaTaiKhoan = 1 ORDER BY ThuTu, MaDangKy
GO

SELECT * FROM vw_TienDoMonHoc WHERE MaTaiKhoan = 1 ORDER BY MaDangKy
GO

SELECT * FROM vw_RadarTaiHocTap WHERE MaTaiKhoan = 1 ORDER BY Ngay
GO

SELECT * FROM vw_TongHopDanhGia
GO

-- Bỏ comment hai dòng dưới để xuất JSON cho sinh viên demo (không phải API đăng nhập).
-- EXEC sp_XuatDuLieuApp @MaTaiKhoan = 1
-- GO

-- PHẦN VII - BỔ SUNG TIẾN ĐỘ CÔNG VIỆC (SQL SYNC)
USE Nhom16_UngDungQLCV;
GO
IF COL_LENGTH('dbo.CongViec','TienDo') IS NULL
BEGIN
 ALTER TABLE dbo.CongViec ADD TienDo INT NOT NULL CONSTRAINT DF_CongViec_TienDo DEFAULT 0 CONSTRAINT CK_CongViec_TienDo CHECK (TienDo BETWEEN 0 AND 100);
END;
GO
UPDATE dbo.CongViec SET TienDo=100 WHERE TrangThai=N'Hoàn thành' AND TienDo<>100;
GO
