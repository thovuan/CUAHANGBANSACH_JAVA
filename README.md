# STL Original – Website bán sách

Đồ án Java, Trường Đại học Công nghệ TP. HCM (HUTECH), năm học 2024–2025. Giảng viên hướng dẫn: thầy Nguyễn Đình Ánh.

Website cho phép khách hàng tìm và đặt mua sách, đồng thời cung cấp khu vực quản lý sách, đơn hàng, tài khoản và doanh thu cho nhân viên.

> Phần mềm phục vụ học tập và thử nghiệm, chưa sẵn sàng để triển khai thực tế. Xem [Hạn chế đã biết](#hạn-chế-đã-biết).

## Công nghệ

| Thành phần | Sử dụng |
|---|---|
| Ngôn ngữ | Java 17 |
| Framework | Spring Boot 3.2.4 (Spring MVC, Spring Data JPA, Validation, Mail) |
| Giao diện | Thymeleaf, HTML/CSS/JavaScript, Google Charts |
| Cơ sở dữ liệu | PostgreSQL |
| Build | Maven (kèm Maven Wrapper) |
| Thư viện khác | Lombok, Jsoup (lọc HTML trong nội dung blog) |

## Chức năng

### Khách hàng

- Đăng ký, đăng nhập, đổi mật khẩu, cập nhật thông tin và ảnh đại diện
- Xem 8 sách bán chạy nhất ở trang chủ
- Tìm sách theo tên, lọc theo thể loại hoặc nhà xuất bản
- Quản lý giỏ hàng, xác nhận đơn, chọn mã khuyến mãi và hình thức thanh toán (chỉ ghi nhận lựa chọn, chưa kết nối cổng thanh toán)
- Tra cứu đơn hàng bằng mã đơn và email
- Tạo thẻ thành viên và tích điểm khi đặt hàng
- Viết blog kèm ảnh và xem blog

### Nhân viên và quản trị

- Quản lý sách: xem, tìm, thêm, sửa, xóa
- Xem danh sách thể loại và nhà xuất bản; thêm, sửa, xóa qua REST API
- Xem và tiếp nhận đơn hàng
- Xem danh sách khách hàng, nhân viên và chức vụ; xóa tài khoản nhân viên
- Thống kê doanh thu, số đơn hàng, số sách bán ra và hoạt động blog

Hệ thống gửi email khi đăng ký, đổi mật khẩu, đổi thông tin khách hàng, xác nhận và tiếp nhận đơn hàng, tạo thẻ và đăng blog. Email được gửi ở luồng nền nên trang không phải chờ; lỗi gửi chỉ được ghi vào log.

### Phân quyền

Quyền được xác định theo mã chức vụ của nhân viên trong bảng `CHITIETCHUCVU`:

| Mã | Vai trò | Phạm vi |
|---|---|---|
| `CV01` | Admin | Toàn bộ, gồm tài khoản khách hàng và nhân viên |
| `CV02` | Nhân viên quản lý sách | Sách, thể loại |
| `CV03` | Nhân viên quản lý đơn hàng | Đơn hàng |

## Cài đặt và chạy

### 1. Yêu cầu

- JDK 17 trở lên
- PostgreSQL, lắng nghe ở cổng 5432 (đã kiểm thử với bản 16)
- Tài khoản Gmail có App Password, nếu cần gửi email

### 2. Chuẩn bị cơ sở dữ liệu

Ứng dụng **không tự tạo bảng** (`spring.jpa.hibernate.ddl-auto = none`). Tạo database rồi nạp [`schema.sql`](database/postgresql/schema.sql):

```bash
createdb -U postgres -E UTF8 cuahangbansach
psql -U postgres -d cuahangbansach -v ON_ERROR_STOP=1 -f database/postgresql/schema.sql
```

Dữ liệu cũ của nhóm nằm trong `database/postgresql/data.local.sql`. File này chứa thông tin cá nhân nên không được đưa lên Git; thành viên nhóm có file thì nạp thêm:

```bash
psql -U postgres -d cuahangbansach -v ON_ERROR_STOP=1 -f database/postgresql/data.local.sql
```

| Bảng | Nội dung |
|---|---|
| `SACH`, `THELOAISACH`, `NXB` | Sách, thể loại, nhà xuất bản |
| `KHACH`, `THE` | Khách hàng, thẻ thành viên |
| `NHANVIEN`, `CHUCVU`, `CHITIETCHUCVU` | Nhân viên, chức vụ, phân công chức vụ |
| `PHIEUMUAHANG`, `CHITIETDATHANG` | Đơn hàng, chi tiết đơn hàng |
| `PHIEUGIAO` | Phiếu giao hàng (chưa được ứng dụng sử dụng) |
| `KHUYENMAI` | Mã khuyến mãi |
| `Blog`, `BookComment` | Bài viết, đánh giá sách |

Nếu không có file dữ liệu, cần tự thêm tối thiểu:

- Chức vụ `CV01`, `CV02`, `CV03`
- Nhân viên có mã `NV01`, vì sách thêm từ trang quản lý được gán cho mã này
- Ít nhất một nhân viên được gán `CV01` trong `CHITIETCHUCVU`. Trang đăng ký nhân viên không gán chức vụ, nên phải thêm trực tiếp vào database.

### 3. Cấu hình

Cấu hình nằm trong [`application.properties`](src/main/resources/application.properties). Mật khẩu database không được ghi trong file, nên bắt buộc đặt `SPRING_DATASOURCE_PASSWORD` hoặc ghi trong `secrets.properties`. Các biến khác dùng khi cần ghi đè giá trị mặc định:

| Biến môi trường | Ý nghĩa |
|---|---|
| `SPRING_DATASOURCE_URL` | Chuỗi kết nối, mặc định `jdbc:postgresql://localhost:5432/cuahangbansach` |
| `SPRING_DATASOURCE_USERNAME` | Tài khoản PostgreSQL, mặc định `tvaitinnovationcenter` |
| `SPRING_DATASOURCE_PASSWORD` | Mật khẩu PostgreSQL |
| `SPRING_MAIL_USERNAME` | Địa chỉ Gmail gửi thư |
| `SPRING_MAIL_PASSWORD` | App Password của Gmail |
| `PASSWORD_PEPPER` | **Bắt buộc.** Chuỗi bí mật tối thiểu 32 ký tự, trộn vào mật khẩu trước khi băm |
| `APP_BASE_URL` | Địa chỉ web dùng trong liên kết đặt lại mật khẩu, mặc định `http://localhost:8080` |
| `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | OAuth client để khách đăng nhập bằng Google |

Thay vì biến môi trường, bạn có thể tạo file `secrets.properties` ở thư mục gốc (đã được `.gitignore` loại trừ), ví dụ:

```properties
spring.datasource.password=mat-khau-cua-ban
password.pepper=chuoi-ngau-nhien-cua-ban
spring.mail.password=app-password-cua-ban
google.client-id=client-id-cua-ban
google.client-secret=client-secret-cua-ban
```

Mật khẩu được băm bằng Argon2id với salt ngẫu nhiên và pepper. Tạo pepper một lần cho mỗi database:

```bash
grep -q '^password.pepper=' secrets.properties || printf '\npassword.pepper=%s\n' "$(openssl rand -base64 32)" >> secrets.properties
```

Giữ một bản sao pepper ở nơi an toàn. Nếu mất hoặc đổi pepper, mọi mật khẩu đã băm sẽ không đăng nhập được nữa. Các máy dùng chung database phải dùng chung pepper.

Để lấy Google client, vào [Google Cloud Console](https://console.cloud.google.com/apis/credentials), tạo OAuth client ID loại **Web application** và thêm Authorized redirect URI `http://localhost:8080/Identity/Guest/Google/Callback`.

Nếu database được tạo từ bản `schema.sql` cũ, chạy thêm [`add_googleid.sql`](database/postgresql/add_googleid.sql) và [`widen_matkhau.sql`](database/postgresql/widen_matkhau.sql).

### 4. Khởi chạy

Chạy lệnh tại thư mục gốc của dự án, vì ảnh tải lên được lưu theo đường dẫn tương đối `./src/main/resources/static/`.

```bash
# Linux / macOS
export SPRING_DATASOURCE_PASSWORD='mat-khau-cua-ban'
sh mvnw spring-boot:run
```

```bat
:: Windows (Command Prompt)
set SPRING_DATASOURCE_PASSWORD=mat-khau-cua-ban
mvnw.cmd spring-boot:run
```

| Trang | Địa chỉ |
|---|---|
| Trang chủ | http://localhost:8080/Home/index |
| Cửa hàng | http://localhost:8080/SHOP/Index |
| Đăng nhập khách hàng | http://localhost:8080/Identity/Guest/Login |
| Đăng nhập nhân viên | http://localhost:8080/Identity/Admin/Login |
| Tra cứu đơn hàng | http://localhost:8080/Tracking/Index |
| Thống kê tổng hợp | http://localhost:8080/Revenue/All |

## Cấu trúc mã nguồn

```text
database/postgresql/     Script tạo bảng
src/main/
├── java/com/cuahangbansach/cuahangbansach_java/
│   ├── Controller/      Xử lý các trang Thymeleaf
│   ├── RestAPI/         REST API trả về JSON
│   ├── Service/         Nghiệp vụ và gửi email
│   ├── Repository/      Truy vấn dữ liệu
│   ├── Model/           Các entity
│   ├── Security/        CORS, mã hóa ký tự UTF-8, RestTemplate
│   ├── Exception/       Xử lý lỗi chung
│   └── Configuration/   Redis, WebSocket (đang tắt)
└── resources/
    ├── templates/       Giao diện Thymeleaf
    ├── static/          CSS, JavaScript, hình ảnh
    └── application.properties
```

## REST API

| Đường dẫn gốc | Chức năng |
|---|---|
| `/api/v1/QLSACH` | Sách, sách bán chạy, thêm sách vào đơn |
| `/api/v1/QLTHELOAI` | Thể loại |
| `/api/v1/QLNXB` | Nhà xuất bản |
| `/api/qldonhang` | Đơn hàng |
| `/api/tracking` | Tra cứu đơn theo `id` và `email` |
| `/api/Guest` | Tài khoản khách hàng |
| `/api/Staff` | Tài khoản nhân viên |
| `/api/rs/` | Dữ liệu đơn hàng cho thống kê |
| `/api/MailSender` | Gửi email thử nghiệm |
| `/api/testmap/GC` | Tra tọa độ theo `address` (OpenStreetMap Nominatim) |

## Hạn chế đã biết

**Thống kê**

- Biểu đồ thống kê cố định ở năm 2024.

**Bảo mật**

- Mật khẩu chưa được băm, REST API chưa có xác thực và một số trang quản lý chưa kiểm tra quyền. Chỉ nên chạy trong môi trường nội bộ với dữ liệu thử nghiệm.

**Chưa hoàn thiện**

- Chạy bằng file `.jar` đã đóng gói sẽ lỗi ở nhiều trang do đường dẫn template; hãy dùng `spring-boot:run`.
- Chưa có giao diện đánh giá sách; chưa có bình luận blog, chat tư vấn và phiếu giao hàng.
- Một số nút thêm, sửa, xóa trên giao diện (thể loại, nhà xuất bản, blog) chưa có xử lý tương ứng.
- Chưa có kiểm thử tự động ngoài bài kiểm tra khởi động ứng dụng; bài này cần kết nối được database.

## Nhóm phát triển

| Thành viên | Công việc |
|---|---|
| Vũ An Thọ | Back-end, hỗ trợ front-end và báo cáo |
| Huỳnh Nguyễn Thanh Sang | Thiết kế giao diện, hỗ trợ back-end, viết báo cáo |
| Phạm Hồng Long | Hỗ trợ viết báo cáo |

## Bản quyền

Bản quyền thuộc về nhóm STL Original. Mọi hành vi sao chép hoặc bán mã nguồn khi chưa được nhóm chấp thuận đều bị coi là vi phạm bản quyền.
