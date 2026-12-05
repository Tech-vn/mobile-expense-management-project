# Ví Thông Minh

Ứng dụng Android quản lý chi tiêu cá nhân, viết bằng Kotlin và Jetpack Compose. Dữ liệu thu chi lưu trên máy bằng SQLite, đăng nhập bằng Firebase Authentication. Đồ án môn Lập trình di động.

## Tính năng

- Đăng ký, đăng nhập bằng email hoặc tài khoản Google. Mỗi tài khoản có dữ liệu riêng.
- Thêm, sửa, xóa giao dịch thu và chi, phân loại theo danh mục.
- Nhập nhanh bằng một câu, ví dụ `hôm nay ăn phở 50k`: app tự đọc số tiền, ngày giờ và gợi ý danh mục.
- Quản lý danh mục: 11 danh mục mặc định, tự thêm hoặc xóa danh mục riêng.
- Ngân sách theo tháng, theo từng danh mục hoặc tổng chi tiêu.
- Báo cáo thống kê thu chi theo danh mục trong tháng hiện tại.
- Xuất dữ liệu ra file CSV.
- Chế độ sáng và tối.

## Công nghệ

| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Kotlin 2.2 |
| Giao diện | Jetpack Compose, Material 3 |
| Kiến trúc | MVVM: Screen, ViewModel, Repository, DAO |
| Bất đồng bộ | Kotlin Coroutines, Flow |
| Cơ sở dữ liệu | SQLite (`SQLiteOpenHelper`) |
| Đăng nhập | Firebase Authentication, Credential Manager (Google) |
| Nhập nhanh | Bộ phân loại văn bản chạy trên máy, không cần mạng |
| Build | Gradle Kotlin DSL, Android Gradle Plugin 9.1 |
| Nền tảng | Android 7.0 (API 24) trở lên, target API 36 |

Điều hướng dùng state trong `AppNavGraph`, khởi tạo đối tượng thủ công qua `AppModule` (không dùng Room, Hilt hay Navigation Compose).

## Cấu trúc dự án

Package gốc: `com.example.chitieu`.

```
mobile-expense-management-project/
├── app/src/main/
│   ├── assets/
│   │   ├── database/
│   │   │   ├── schema.sql              # Tạo bảng
│   │   │   └── seed.sql                # Danh mục mặc định cho mỗi tài khoản
│   │   └── smartentry/                 # Model gợi ý danh mục
│   └── java/com/example/chitieu/
│       ├── MainActivity.kt
│       ├── ChiTieuApp.kt               # Application class
│       ├── data/
│       │   ├── local/                  # AppDatabase, SqlScriptRunner, dao/, entity/
│       │   └── repository/             # User, Category, Transaction, Budget, Data
│       ├── di/AppModule.kt             # Tạo Database, DAO, Repository
│       ├── smartentry/                 # Đọc số tiền, ngày giờ, phân loại danh mục
│       ├── ui/
│       │   ├── navigation/             # AppNavGraph
│       │   ├── auth/                   # Đăng nhập, đăng ký
│       │   ├── home/  transaction/  category/  budget/  report/  settings/
│       │   ├── quickentry/             # Thẻ nhập nhanh
│       │   ├── components/             # Thành phần dùng chung
│       │   └── theme/
│       └── util/                       # CurrencyFormatter, DateUtils
├── smartentry-training/                # Script train model nhập nhanh (Python)
├── gradle/libs.versions.toml           # Phiên bản thư viện
└── README.md
```

## Kiến trúc và luồng dữ liệu

```
Screen  →  ViewModel  →  Repository  →  DAO  →  SQLite
  ▲                                                │
  └─────────── Flow / StateFlow ◄──────────────────┘

Firebase Authentication  →  cấp userId  →  DAO lọc dữ liệu theo userId
```

- Mọi thao tác ghi chạy trên một luồng nền duy nhất nên thứ tự lệnh luôn đúng.
- Sau mỗi lần ghi, `AppDatabase.changes` phát tín hiệu để các `Flow` truy vấn lại và giao diện tự cập nhật.
- Mọi câu truy vấn của `TransactionDao`, `CategoryDao`, `BudgetDao` đều có điều kiện `userId`, nên đăng nhập tài khoản khác sẽ không thấy dữ liệu của tài khoản trước.
- Các ViewModel trong màn hình chính được tạo theo `key` gắn với `userId`, nên không giữ lại trạng thái của tài khoản cũ.

## Cơ sở dữ liệu

| Bảng | Nội dung |
|---|---|
| `categories` | Danh mục, khóa chính `(userId, id)` |
| `transactions` | Giao dịch thu chi, có `userId` |
| `budgets` | Ngân sách theo tháng, có `userId` |
| `seeded_users` | Đánh dấu tài khoản đã được nạp danh mục mặc định |
| `users` | Bảng cũ từ thời đăng nhập cục bộ, hiện không dùng |

- Lần đầu đăng nhập, `seed.sql` nạp 11 danh mục mặc định cho tài khoản đó. Tài khoản mới bắt đầu với 0 giao dịch.
- "Đặt lại dữ liệu" trong Cài đặt chỉ xóa và nạp lại dữ liệu của tài khoản đang đăng nhập.
- `DB_VERSION` hiện là 2. Khi đổi cấu trúc bảng, tăng `DB_VERSION` rồi thêm một khối `if (oldVersion < N)` trong `AppDatabase.onUpgrade` (dùng `ALTER TABLE`) để không làm mất dữ liệu người dùng, đồng thời sửa `schema.sql` cho bản cài mới.

## Cài đặt và chạy

1. Cài Android Studio bản mới và JDK đi kèm.
2. Clone repo và mở thư mục dự án bằng Android Studio, chờ Gradle sync.
3. Tạo dự án Firebase, thêm app Android với package `com.example.chitieu`.
4. Trong Firebase Console, mục Authentication, bật hai phương thức **Email/Password** và **Google**.
5. Lấy SHA-1 của khóa debug bằng lệnh `./gradlew signingReport`, thêm vào mục *Add fingerprint* của app trong Firebase.
6. Tải `google-services.json` và đặt vào thư mục `app/`.
7. Chạy ứng dụng trên máy ảo hoặc điện thoại thật.

Đăng nhập Google chỉ hoạt động khi SHA-1 của khóa ký APK đã được thêm vào Firebase. Mỗi người trong nhóm build bằng khóa debug riêng thì cần thêm SHA-1 của mình.

## Build APK để demo

Để mọi người cài cùng một file APK và đăng nhập Google được, build bản release bằng một khóa ký riêng:

1. Tạo keystore:
   ```
   keytool -genkeypair -v -keystore app/demo.jks -alias demo -keyalg RSA -keysize 2048 -validity 10000
   ```
2. Lấy SHA-1 của khóa này (`keytool -list -v -keystore app/demo.jks -alias demo`), thêm vào Firebase, rồi tải lại `google-services.json`.
3. Khai báo `signingConfigs` tên `demo` trong `app/build.gradle.kts` và gán cho `buildTypes.release`.
4. Build:
   ```
   ./gradlew assembleRelease
   ```
   File ra ở `app/build/outputs/apk/release/app-release.apk`.
5. Đưa APK lên nơi có link tải trực tiếp (Google Drive cá nhân hoặc GitHub Releases), rồi tạo mã QR từ link đó.

Không commit file `*.jks` lên Git. Thêm `*.jks` vào `.gitignore` và gửi keystore cho nhóm qua kênh riêng. Người cài cần bật "Cài đặt ứng dụng từ nguồn không xác định", và chỉ thiết bị Android cài được APK.

## Nhập nhanh thông minh

Phần đọc câu chi tiêu tiếng Việt gồm: luật đọc số tiền (`50k`, `1tr2`, `2 củ`...), luật đọc ngày giờ (`hôm qua`, `7h30 tối`...) và một mô hình học máy nhỏ đoán danh mục, chạy hoàn toàn trên máy. App còn nhớ các lựa chọn danh mục do người dùng sửa. Cách train lại model và dữ liệu huấn luyện xem trong [smartentry-training/README.md](smartentry-training/README.md).

## Hạn chế

- Dữ liệu chỉ lưu trên thiết bị, chưa đồng bộ đám mây.
- Chỉ có bản Android.
- Một số mục trong Cài đặt chưa hoạt động đầy đủ: khóa ứng dụng, nhắc nhở hằng ngày, đổi ngôn ngữ. Các cài đặt chưa được lưu sau khi tắt ứng dụng.
- Chưa có chức năng quên mật khẩu và xác thực email.
- Bộ nhớ học danh mục của nhập nhanh đang dùng chung cho mọi tài khoản trên cùng một máy.

## Hướng phát triển

- Đồng bộ dữ liệu lên đám mây.
- Mục tiêu tiết kiệm, chia tiền nhóm, giao dịch định kỳ.
- Lưu cài đặt, khóa ứng dụng bằng PIN hoặc vân tay.
- Trợ lý tài chính bằng AI và dự đoán chi tiêu.

## Nhóm thực hiện

| Họ tên | MSSV | GitHub | Đóng góp |
|---|---|---|---|
| Phan Triều Cường | 034205002849 | [PhanTrieuCuong123](https://github.com/PhanTrieuCuong123) | Cấu hình project<br>Tầng database SQLite và repository<br>Tính năng Nhập nhanh thông minh<br>Chỉnh sửa giao diện<br>Tích hợp Firebase Authentication<br>Thiết kế slide |
| Thân Xuân ... | 060205013221 | [Tech-vn](https://github.com/Tech-vn)<br>keyeuduoi897-a... | Tạo project gốc và phân chia cấu trúc thư mục<br>Thiết kế đăng nhập<br>Thiết kế Figma, UI và Navigation<br>Viết báo cáo<br>Thuyết trình |
| Lê Hà Vỹ | 05220516955 | [LEEHAVY](https://github.com/LEEHAVY) | |
