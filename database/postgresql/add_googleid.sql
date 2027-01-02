-- Cap nhat database da tao truoc khi co dang nhap bang Google. Chay lai nhieu lan van an toan.
ALTER TABLE KHACH ADD COLUMN IF NOT EXISTS googleid varchar(255) UNIQUE;
