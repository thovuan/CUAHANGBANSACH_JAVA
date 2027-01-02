-- Mo rong cot mat khau de chua duoc chuoi bam (BCrypt 60 ky tu, Argon2 khoang 100). Chay lai nhieu lan van an toan.
BEGIN;
ALTER TABLE KHACH ALTER COLUMN matkhau TYPE varchar(255);
ALTER TABLE NHANVIEN ALTER COLUMN matkhau TYPE varchar(255);
COMMIT;
