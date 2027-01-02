-- Schema PostgreSQL cho STL Original, chuyen tu schema SQL Server cua nhom.
-- Ten bang/cot khong dat trong dau nhay nen khong phan biet hoa thuong.

BEGIN;

CREATE TABLE CHUCVU (
    machucvu varchar(10) NOT NULL,
    tenchucvu varchar(50) NOT NULL,
    tinhtrang varchar(50),
    PRIMARY KEY (machucvu)
);

CREATE TABLE NHANVIEN (
    manhanvien varchar(20) NOT NULL,
    tendangnhap varchar(50) NOT NULL,
    tennhanvien varchar(50),
    matkhau varchar(255) NOT NULL,
    email varchar(100),
    avatar varchar(255),
    PRIMARY KEY (manhanvien)
);

CREATE TABLE CHITIETCHUCVU (
    manhanvien varchar(20) NOT NULL,
    machucvu varchar(10) NOT NULL,
    thoihanhopdong timestamp NOT NULL,
    PRIMARY KEY (manhanvien, machucvu),
    FOREIGN KEY (machucvu) REFERENCES CHUCVU (machucvu),
    FOREIGN KEY (manhanvien) REFERENCES NHANVIEN (manhanvien)
);

CREATE TABLE KHACH (
    makhachhang varchar(30) NOT NULL,
    tenkhachhang varchar(50) NOT NULL,
    diachi varchar(150) NOT NULL,
    sdt varchar(11) NOT NULL,
    email varchar(100),
    avatar varchar(255),
    tendangnhap varchar(50),
    matkhau varchar(255),
    googleid varchar(255) UNIQUE,
    PRIMARY KEY (makhachhang)
);

CREATE TABLE THE (
    mathe varchar(20) NOT NULL,
    diemthe integer,
    makhachhang varchar(30) NOT NULL,
    PRIMARY KEY (mathe),
    FOREIGN KEY (makhachhang) REFERENCES KHACH (makhachhang)
);

CREATE TABLE THELOAISACH (
    matheloai varchar(50) NOT NULL,
    tentheloai varchar(50) NOT NULL,
    avatar varchar(255),
    PRIMARY KEY (matheloai)
);

CREATE TABLE NXB (
    manxb varchar(10) NOT NULL,
    tennxb varchar(50) NOT NULL,
    avatar varchar(255),
    PRIMARY KEY (manxb)
);

CREATE TABLE SACH (
    masach varchar(10) NOT NULL,
    tensach varchar(50) NOT NULL,
    soluonghienco integer NOT NULL,
    dacdiem varchar(100),
    anhsanpham varchar(255),
    DVT varchar(20) NOT NULL,
    dongia integer NOT NULL,
    matheloai varchar(50) NOT NULL,
    manhanvien varchar(20) NOT NULL,
    manxb varchar(10) NOT NULL,
    PRIMARY KEY (masach),
    FOREIGN KEY (manhanvien) REFERENCES NHANVIEN (manhanvien),
    FOREIGN KEY (manxb) REFERENCES NXB (manxb),
    FOREIGN KEY (matheloai) REFERENCES THELOAISACH (matheloai)
);

CREATE TABLE PHIEUMUAHANG (
    maphieumuahang varchar(30) NOT NULL,
    ngaylap timestamptz NOT NULL,
    tinhtrangthanhtoan varchar(50) NOT NULL,
    tinhtrang varchar(50) NOT NULL,
    makhachhang varchar(30),
    cost bigint,
    PRIMARY KEY (maphieumuahang),
    FOREIGN KEY (makhachhang) REFERENCES KHACH (makhachhang)
);

CREATE TABLE CHITIETDATHANG (
    maphieumuahang varchar(30) NOT NULL,
    masach varchar(10) NOT NULL,
    soluongmua integer NOT NULL,
    tinhtranggiao varchar(50) NOT NULL,
    PRIMARY KEY (maphieumuahang, masach),
    FOREIGN KEY (maphieumuahang) REFERENCES PHIEUMUAHANG (maphieumuahang),
    FOREIGN KEY (masach) REFERENCES SACH (masach)
);

CREATE TABLE PHIEUGIAO (
    maphieugiao varchar(10) NOT NULL,
    ngaylap timestamp NOT NULL,
    soluonggiao integer NOT NULL,
    ngaygiaodukien timestamp NOT NULL,
    tinhtranggiao varchar(50) NOT NULL,
    maphieumuahang varchar(30) NOT NULL,
    masach varchar(10) NOT NULL,
    manhanvien varchar(20) NOT NULL,
    PRIMARY KEY (maphieugiao),
    FOREIGN KEY (maphieumuahang, masach) REFERENCES CHITIETDATHANG (maphieumuahang, masach),
    FOREIGN KEY (manhanvien) REFERENCES NHANVIEN (manhanvien)
);

CREATE TABLE KHUYENMAI (
    code varchar(50) NOT NULL,
    description varchar(255) NOT NULL,
    discount integer NOT NULL,
    quantity integer NOT NULL,
    conditioncost bigint NOT NULL,
    PRIMARY KEY (code)
);

CREATE TABLE Blog (
    id_blog varchar(50) NOT NULL,
    ngayviet timestamp NOT NULL,
    title varchar(50) NOT NULL,
    Bcontent varchar(255) NOT NULL,
    picture varchar(255),
    makhachhang varchar(30) NOT NULL,
    PRIMARY KEY (id_blog),
    FOREIGN KEY (makhachhang) REFERENCES KHACH (makhachhang)
);

CREATE TABLE BookComment (
    id varchar(50) NOT NULL,
    ngaylap timestamp NOT NULL,
    title varchar(50) NOT NULL,
    cmtcontent varchar(255) NOT NULL,
    star integer,
    picture varchar(255),
    masach varchar(10) NOT NULL,
    PRIMARY KEY (id),
    FOREIGN KEY (masach) REFERENCES SACH (masach)
);

CREATE INDEX ON CHITIETCHUCVU (machucvu);
CREATE INDEX ON THE (makhachhang);
CREATE INDEX ON SACH (manhanvien);
CREATE INDEX ON SACH (manxb);
CREATE INDEX ON SACH (matheloai);
CREATE INDEX ON PHIEUMUAHANG (makhachhang);
CREATE INDEX ON CHITIETDATHANG (masach);
CREATE INDEX ON PHIEUGIAO (maphieumuahang, masach);
CREATE INDEX ON PHIEUGIAO (manhanvien);
CREATE INDEX ON Blog (makhachhang);
CREATE INDEX ON BookComment (masach);

COMMIT;
