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
| Bảo mật | Argon2id (Spring Security Crypto, Bouncy Castle), đăng nhập Google OAuth 2.0 |
| Thư viện khác | Lombok, Jsoup (lọc HTML trong nội dung blog) |

## Chức năng

### Khách hàng

- Đăng ký, đăng nhập bằng tài khoản thường hoặc Google
- Đổi mật khẩu, đặt lại mật khẩu qua email, cập nhật thông tin và ảnh đại diện
- Xem 8 sách bán chạy nhất ở trang chủ
- Tìm sách theo tên, lọc theo thể loại hoặc nhà xuất bản
- Quản lý giỏ hàng, xác nhận đơn, chọn mã khuyến mãi và hình thức thanh toán (chỉ ghi nhận lựa chọn, chưa kết nối cổng thanh toán)
- Tra cứu đơn hàng bằng mã đơn và email
- Tạo thẻ thành viên và tích điểm khi đặt hàng
- Viết blog kèm ảnh và xem blog

### Nhân viên và quản trị

- Đăng ký, đăng nhập, đổi mật khẩu, đặt lại mật khẩu qua email
- Quản lý sách: xem, tìm, thêm, sửa, xóa
- Xem danh sách thể loại và nhà xuất bản; thêm, sửa, xóa qua REST API
- Xem và tiếp nhận đơn hàng
- Xem danh sách khách hàng, nhân viên và chức vụ; xóa tài khoản nhân viên
- Thống kê doanh thu, số đơn hàng, số sách bán ra và hoạt động blog

Hệ thống gửi email khi đăng ký, đổi hoặc đặt lại mật khẩu, đổi thông tin khách hàng, xác nhận và tiếp nhận đơn hàng, tạo thẻ và đăng blog. Email được gửi ở luồng nền nên trang không phải chờ; lỗi gửi chỉ được ghi vào log.

### Phân quyền

Quyền được xác định theo mã chức vụ của nhân viên trong bảng `CHITIETCHUCVU`:

| Mã | Vai trò | Phạm vi |
|---|---|---|
| `CV01` | Admin | Toàn bộ, gồm tài khoản khách hàng và nhân viên |
| `CV02` | Nhân viên quản lý sách | Sách, thể loại, nhà xuất bản, trang thống kê `/Revenue` |
| `CV03` | Nhân viên quản lý đơn hàng | Đơn hàng, doanh thu |

Khách chỉ xem và sửa được thông tin, đơn hàng của chính mình. Nhân viên chưa được gán chức vụ không vào được trang quản lý.

### Tài khoản và mật khẩu

- **Băm mật khẩu:** Argon2id với salt ngẫu nhiên cho từng mật khẩu và pepper chung nằm ngoài database. Mật khẩu dài 8–20 ký tự, có chữ cái, chữ số và ký tự đặc biệt.
- **Đổi mật khẩu:** phải nhập đúng mật khẩu hiện tại.
- **Quên mật khẩu:** nhập tên đăng nhập để nhận liên kết qua email. Liên kết có hạn 30 phút, chỉ dùng được một lần và mỗi tài khoản chỉ được gửi một thư trong 2 phút. Tài khoản phải có email.
- **Đăng nhập bằng Google:** lần đầu sẽ tạo khách hàng mới với tên và email từ Google, tên đăng nhập và mật khẩu để trống, rồi chuyển đến trang bổ sung số điện thoại và địa chỉ. Hệ thống không tự gộp với tài khoản cũ trùng email.

## Cài đặt và chạy

### 1. Yêu cầu

- JDK 17 trở lên
- PostgreSQL, lắng nghe ở cổng 5432 (đã kiểm thử với bản 16 và 19)
- Tài khoản Gmail có App Password, nếu cần gửi email (bắt buộc với chức năng quên mật khẩu)
- Google OAuth client, nếu cần đăng nhập bằng Google

### 2. Chuẩn bị cơ sở dữ liệu

Ứng dụng **không tự tạo bảng** (`spring.jpa.hibernate.ddl-auto = none`). Tạo tài khoản PostgreSQL cho ứng dụng (bỏ qua nếu đã có), tạo database rồi nạp [`schema.sql`](database/postgresql/schema.sql):

```bash
sudo -u postgres createuser --createdb --pwprompt tvaitinnovationcenter
createdb -h localhost -U tvaitinnovationcenter -T template0 -E UTF8 cuahangbansach
psql -h localhost -U tvaitinnovationcenter -d cuahangbansach -v ON_ERROR_STOP=1 -f database/postgresql/schema.sql
```

Dữ liệu cũ của nhóm nằm trong `database/postgresql/data.local.sql`. File này chứa thông tin cá nhân nên không được đưa lên Git; thành viên nhóm có file thì nạp thêm:

```bash
psql -h localhost -U tvaitinnovationcenter -d cuahangbansach -v ON_ERROR_STOP=1 -f database/postgresql/data.local.sql
```

Mật khẩu trong file này ở dạng chữ thường. Các tài khoản đó vẫn đăng nhập được, và mật khẩu chỉ được băm khi người dùng đổi hoặc đặt lại.

Nếu database được tạo từ bản `schema.sql` cũ, chạy thêm hai file cập nhật (chạy lại nhiều lần vẫn an toàn):

```bash
psql -h localhost -U tvaitinnovationcenter -d cuahangbansach -v ON_ERROR_STOP=1 -f database/postgresql/add_googleid.sql
psql -h localhost -U tvaitinnovationcenter -d cuahangbansach -v ON_ERROR_STOP=1 -f database/postgresql/widen_matkhau.sql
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

Cấu hình chung nằm trong [`application.properties`](src/main/resources/application.properties). Các giá trị bí mật đặt trong file `secrets.properties` ở thư mục gốc (đã được `.gitignore` loại trừ, **không đưa lên Git**):

```properties
spring.datasource.password=mat-khau-cua-ban
password.pepper=chuoi-ngau-nhien-cua-ban
spring.mail.password=app-password-cua-ban
google.client-id=client-id-cua-ban
google.client-secret=client-secret-cua-ban
```

Cũng có thể dùng biến môi trường, và biến môi trường được ưu tiên hơn file. Sau khi đổi cấu hình, cần khởi động lại ứng dụng.

| Khóa | Biến môi trường | Bắt buộc | Ý nghĩa |
|---|---|---|---|
| `spring.datasource.password` | `SPRING_DATASOURCE_PASSWORD` | Có | Mật khẩu PostgreSQL |
| `password.pepper` | `PASSWORD_PEPPER` | Có | Chuỗi bí mật tối thiểu 32 ký tự, trộn vào mật khẩu trước khi băm |
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` | Không | Mặc định `jdbc:postgresql://localhost:5432/cuahangbansach` |
| `spring.datasource.username` | `SPRING_DATASOURCE_USERNAME` | Không | Mặc định `tvaitinnovationcenter` |
| `spring.mail.username` | `SPRING_MAIL_USERNAME` | Khi gửi email | Địa chỉ Gmail gửi thư |
| `spring.mail.password` | `SPRING_MAIL_PASSWORD` | Khi gửi email | App Password của Gmail |
| `google.client-id`, `google.client-secret` | `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET` | Khi đăng nhập Google | OAuth client của Google |
| `app.base-url` | `APP_BASE_URL` | Khi dùng tên miền thật | Địa chỉ web trong liên kết đặt lại mật khẩu, mặc định `http://localhost:8080` |
| `server.address` | `SERVER_ADDRESS` | Không | Mặc định `0.0.0.0` (mọi máy trong mạng); đặt `127.0.0.1` để chỉ máy này truy cập được |

**Pepper.** Tạo một lần cho mỗi database. Lệnh sau không làm gì nếu đã có pepper:

```bash
grep -q '^password.pepper=' secrets.properties 2>/dev/null || printf '\npassword.pepper=%s\n' "$(openssl rand -base64 32)" >> secrets.properties
```

Giữ một bản sao pepper ở nơi an toàn. Nếu mất hoặc đổi pepper, mọi mật khẩu đã băm sẽ không đăng nhập được nữa. Các máy dùng chung database phải dùng chung pepper.

**Gmail.** Bật xác minh 2 bước rồi tạo mật khẩu tại [App Passwords](https://myaccount.google.com/apppasswords). Mật khẩu đăng nhập Gmail thông thường không dùng được.

**Google OAuth.** Trong [Google Cloud Console](https://console.cloud.google.com/apis/credentials), tạo OAuth client ID loại **Web application** và thêm Authorized redirect URI `http://localhost:8080/Identity/Guest/Google/Callback`. Khi thử, mở web bằng `localhost`, không dùng `127.0.0.1`. Nếu ứng dụng Google đang ở chế độ Testing, thêm email đăng nhập vào **Test users**.

### 4. Khởi chạy

Chạy lệnh tại thư mục gốc của dự án, để ứng dụng đọc được `secrets.properties` và lưu ảnh tải lên đúng chỗ (`./src/main/resources/static/`).

```bash
# Linux / macOS
sh mvnw spring-boot:run
```

```bat
:: Windows (Command Prompt)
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
database/postgresql/     Script tạo bảng và cập nhật database cũ
src/main/
├── java/com/cuahangbansach/cuahangbansach_java/
│   ├── Controller/      Xử lý các trang Thymeleaf
│   ├── RestAPI/         REST API trả về JSON
│   ├── Service/         Nghiệp vụ, băm mật khẩu, đăng nhập Google, gửi email
│   ├── Repository/      Truy vấn dữ liệu
│   ├── Model/           Các entity
│   ├── Security/        Chặn truy cập theo quyền, CORS, mã hóa ký tự UTF-8
│   ├── Exception/       Xử lý lỗi chung
│   └── Configuration/   Redis, WebSocket (đang tắt)
└── resources/
    ├── templates/       Giao diện Thymeleaf
    ├── static/          CSS, JavaScript, hình ảnh
    └── application.properties
```

## REST API

| Đường dẫn gốc | Chức năng | Quyền |
|---|---|---|
| `/api/v1/QLSACH` | Sách, sách bán chạy, thêm sách vào đơn | Xem: mọi người; sửa: `CV02`; thêm vào đơn (`/Buy`): chủ đơn, `CV03` |
| `/api/v1/QLTHELOAI` | Thể loại | Xem: mọi người; sửa: `CV02` |
| `/api/v1/QLNXB` | Nhà xuất bản | Xem: mọi người; sửa: `CV02` |
| `/api/tracking` | Tra cứu đơn theo `id` và `email` | Mọi người |
| `/api/Guest` | Tài khoản khách hàng | Đăng ký, đăng nhập, đổi mật khẩu: mọi người; thông tin: chính khách đó; danh sách: `CV01` |
| `/api/Staff` | Tài khoản nhân viên | Đăng nhập, đổi mật khẩu: mọi người; thông tin: chính nhân viên đó; tạo mới: `CV01` |
| `/api/qldonhang` | Đơn hàng | Chủ đơn; danh sách: `CV03` |
| `/api/rs/` | Dữ liệu đơn hàng cho thống kê | `CV03` |
| `/api/MailSender` | Gửi email thử nghiệm | `CV01` |
| `/api/testmap/GC` | Tra tọa độ theo `address` (OpenStreetMap Nominatim) | `CV01` |

`CV01` có mọi quyền. Để gọi API cần quyền, đăng nhập qua `/api/Guest/Login` hoặc `/api/Staff/Login` rồi gửi kèm cookie phiên. API trả về `401` khi chưa đăng nhập, `403` khi không đủ quyền, và không bao giờ trả về mật khẩu. Đổi mật khẩu cần các trường `tendangnhap`, `oldpass`, `matkhau` và `retypedpass`.

API mới mặc định chỉ dành cho `CV01`, trừ các API dưới `/api/v1/`. Quy tắc nằm trong [`AccessInterceptor.java`](src/main/java/com/cuahangbansach/cuahangbansach_java/Security/AccessInterceptor.java).

## Hạn chế đã biết

**Thống kê**

- Biểu đồ thống kê cố định ở năm 2024.

**Bảo mật**

- Chưa có chống giả mạo yêu cầu (CSRF) và chưa giới hạn số lần đăng nhập sai.
- Trang thẻ thành viên `/Identity/Guest/CardDetail/{id}` chưa kiểm tra chủ thẻ.
- Trang đăng ký nhân viên mở công khai, nhưng tài khoản mới không có quyền cho đến khi được gán chức vụ.
- Thời hạn hợp đồng trong `CHITIETCHUCVU` chưa được dùng khi kiểm tra quyền.
- Chưa cấu hình HTTPS. Chỉ nên chạy trong môi trường nội bộ với dữ liệu thử nghiệm.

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
