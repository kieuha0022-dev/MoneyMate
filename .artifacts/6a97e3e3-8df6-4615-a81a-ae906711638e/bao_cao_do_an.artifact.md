# BÁO CÁO ĐỒ ÁN TỐT NGHIỆP
## ĐỀ TÀI: XÂY DỰNG VÀ PHÁT TRIỂN ỨNG DỤNG QUẢN LÝ CHI TIÊU CÁ NHÂN – MONEYMATE

---

## THÔNG TIN CHUNG
- **Tên đề tài:** Ứng dụng quản lý chi tiêu cá nhân **MoneyMate** trên nền tảng Android.
- **Lĩnh vực:** Phát triển ứng dụng di động, Công nghệ phần mềm, Trí tuệ nhân tạo (AI) trên thiết bị.
- **Công nghệ cốt lõi:** Kotlin, Jetpack Compose, Room Database, MVVM Architecture, Material 3, WorkManager.
- **Thông tin sinh viên / Giảng viên:** [ĐỂ TRỐNG THEO YÊU CẦU]

---

## MỤC LỤC
1. **Chương 1:** Tổng quan đề tài và Giới thiệu phần mềm MoneyMate
2. **Chương 2:** Cơ sở lý thuyết và Công nghệ phát triển
3. **Chương 3:** Phân tích và Thiết kế hệ thống
4. **Chương 4:** Hiện thực hóa và Lập trình mã nguồn hệ thống
5. **Chương 5:** Kiểm thử và Đánh giá hệ thống
6. **Chương 6:** Kết luận và Hướng phát triển
7. **Phụ lục:** Hướng dẫn sử dụng chi tiết phần mềm MoneyMate

---

## CHƯƠNG 1: TỔNG QUAN ĐỀ TÀI VÀ GIỚI THIỆU PHẦN MỀM MONEYMATE

### 1.1. Đặt vấn đề và tính cấp thiết
Trong cuộc sống hiện đại, việc kiểm soát tài chính cá nhân là chìa khóa quan trọng giúp mỗi người đạt được sự tự do và ổn định tài chính. Tuy nhiên, phần lớn mọi người vẫn ghi chép chi tiêu bằng phương pháp thủ công hoặc sử dụng các ứng dụng cồng kềnh, thiếu bảo mật. Từ nhu cầu thực tế đó, đề tài **"Xây dựng và phát triển ứng dụng quản lý chi tiêu cá nhân – MoneyMate"** được chọn nhằm tạo ra một công cụ tài chính thông minh, bảo mật tuyệt đối, giao diện bắt mắt và hỗ trợ AI trực quan ngay trên thiết bị Android.

### 1.2. Mục tiêu đề tài
- **Phát triển ứng dụng Android Native** với hiệu năng tối ưu, vận hành mượt mà.
- **Ứng dụng công nghệ giao diện hiện đại nhất:** Jetpack Compose kết hợp Material 3 và phong cách màu sắc hồng pastel (`#F4A6B8`).
- **Đảm bảo bảo mật đa lớp:** Mã hóa mật khẩu chuẩn SHA-256, khóa PIN bảo mật và phân tách dữ liệu độc lập giữa các người dùng (`Multi-User Isolation`).
- **Tích hợp các tính năng thông minh:** Trợ lý AI phân tích ngôn ngữ tự nhiên và cố vấn tài chính, Biểu đồ thống kê Canvas, Thông báo tổng kết ngày tự động qua WorkManager.

### 1.3. Giới thiệu tổng quan hệ sinh thái phần mềm MoneyMate
Phần mềm **MoneyMate** được tổ chức chặt chẽ thành hệ thống 5 tab điều hướng dưới cùng (**Bottom Navigation**) và 7 màn hình chức năng chính:
1. **Trang chủ (`HomeScreen`):** Tổng quan số dư hiện đại, tổng thu, tổng chi, danh sách giao dịch gần đây và **Trợ lý AI nhập nhanh** câu lệnh tự nhiên.
2. **Thêm giao dịch (`AddTransactionScreen`):** Giao diện biểu mẫu ghi nhận khoản Thu/Chi, số tiền, danh mục, ngày và ghi chú lưu trực tiếp vào CSDL Room.
3. **Quản lý danh mục (`CategoryScreen`):** Quản lý danh mục thu chi cố định và thêm/xóa danh mục tùy chỉnh.
4. **Thống kê (`StatisticsScreen`):** Báo cáo tài chính trực quan kết hợp **Biểu đồ tròn (Pie Chart)** vẽ bằng Compose `Canvas` với màu sắc pastel độc lập cho từng danh mục, đi kèm **Cố vấn tài chính AI**.
5. **Quản lý ngân sách (`BudgetScreen`):** Thiết lập hạn mức chi tiêu hàng tháng theo danh mục kèm thanh tiến độ (`LinearProgressIndicator`) và cảnh báo tự động khi đạt 80% hoặc vượt ngân sách.
6. **Lịch sử giao dịch (`HistoryScreen`):** Tra cứu, tìm kiếm thông minh theo từ khóa và lọc theo loại thu/chi.
7. **Hồ sơ cá nhân & Bảo mật (`ProfileScreen`, `LoginScreen`, `RegisterScreen`, `PinLockScreen`):** Đăng nhập/Đăng ký mã hóa SHA-256, đổi ảnh đại diện (Coil), đổi mật khẩu và bật thông báo nhắc nhở hằng ngày.

---

## CHƯƠNG 2: CƠ SỞ LÝ THUYẾT VÀ CÔNG NGHỆ PHÁT TRIỂN

### 2.1. Ngôn ngữ Kotlin & Coroutines
Kotlin là ngôn ngữ lập trình hiện đại, an toàn kiểu dữ liệu, giảm thiểu tối đa lỗi `NullPointerException`. Kết hợp với **Kotlin Coroutines**, ứng dụng xử lý các tác vụ bất đồng bộ (truy vấn Room Database, xử lý AI) dưới nền (background threads) một cách an toàn mà không làm đơ giao diện chính (UI Thread).

### 2.2. Giao diện khai báo Jetpack Compose & Material 3
Jetpack Compose là framework UI hiện đại của Google cho phép xây dựng giao diện theo mô hình lập trình khai báo. Kết hợp với hệ thống **Material 3**, ứng dụng sở hữu các khối thẻ bo góc mềm mại, hiệu ứng chuyển cảnh mượt mà (`fadeIn`/`fadeOut`) và trải nghiệm thị giác cao cấp.

### 2.3. Cơ sở dữ liệu Room & Kiến trúc MVVM
- **Room Database:** Thư viện ORM chuẩn của Android giúp quản lý cơ sở dữ liệu SQLite thông qua các DAO và Entity, hỗ trợ kiểm tra câu lệnh SQL tại thời điểm biên dịch.
- **Kiến trúc MVVM (Model - View - ViewModel):** Tách biệt hoàn toàn giữa giao diện (`View`), logic nghiệp vụ (`ViewModel`) và tầng dữ liệu (`Repository`), giúp mã nguồn dễ bảo trì, dễ kiểm thử và tuân thủ nguyên lý thiết kế phần mềm hiện đại.

---

## CHƯƠNG 3: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG

### 3.1. Thiết kế Cơ sở dữ liệu (Room Database Schema)
Hệ thống quản lý dữ liệu bao gồm 5 bảng liên kết chặt chẽ với nhau qua khóa ngoại `userId`:
1. **User:** `id` (PK), `name`, `email`, `passwordHash`, `avatar`, `currency`.
2. **Transaction:** `id` (PK), `userId` (FK), `amount`, `type`, `categoryName`, `date`, `timestamp`, `note`.
3. **Category:** `id` (PK), `name`, `type`, `icon`.
4. **Budget:** `id` (PK), `userId` (FK), `categoryName`, `monthlyLimit`, `monthYear`.
5. **Notification:** `id` (PK), `title`, `message`, `timestamp`, `isRead`.

### 3.2. Luồng liên kết dữ liệu nghiệp vụ (Data Flow)
- **Xác thực & Bảo mật:** Dữ liệu người dùng được mã hóa mật khẩu qua `SecurityUtils` (SHA-256). Khi đăng nhập thành công, `MoneyMateViewModel` lưu trữ `currentUserId`.
- **Cô lập dữ liệu:** Mọi câu lệnh truy vấn giao dịch và ngân sách đều được lọc theo `userId` hiện tại, đảm bảo mỗi tài khoản chỉ xem và thao tác trên dữ liệu chi tiêu của chính mình.
- **Cập nhật thời gian thực:** Mọi thao tác Thêm/Sửa/Xóa giao dịch đều cập nhật trực tiếp vào Room DB, kích hoạt LiveData tự động tính toán lại số dư, tổng thu, tổng chi và vẽ lại biểu đồ trên UI ngay lập tức.

---

## CHƯƠNG 4: HIỆN THỰC HÓA VÀ LẬP TRÌNH MÃ NGUỒN

### 4.1. Cấu trúc thư mục dự án
```text
com.example.moneymate/
├── data/
│   ├── dao/         # UserDao, CategoryDao, TransactionDao, BudgetDao
│   ├── database/    # MoneyMateDatabase (Room Database Singleton)
│   └── entity/      # UserEntity, CategoryEntity, TransactionEntity, BudgetEntity, NotificationEntity
├── repository/      # MoneyMateRepository (Tầng trung gian xử lý dữ liệu)
├── ui/
│   ├── screens/     # HomeScreen, AddTransactionScreen, CategoryScreen, StatisticsScreen, BudgetScreen, HistoryScreen, ProfileScreen, LoginScreen, RegisterScreen, PinLockScreen, AiChatScreen
│   └── theme/       # Color.kt, Theme.kt (Material 3 Pastel Theme)
├── utils/           # AiAssistantHelper, SecurityUtils, ReminderWorker
└── viewmodel/       # MoneyMateViewModel (Quản lý trạng thái UI & Coroutines)
```

### 4.2. Các module lập trình tiêu biểu
- **Bảo mật mật khẩu (`SecurityUtils`):** Hàm băm SHA-256 bảo vệ tuyệt đối thông tin đăng ký/đăng nhập.
- **Trợ lý AI thông minh (`AiAssistantHelper`):** Xử lý ngôn ngữ tự nhiên để bóc tách số tiền và danh mục, đồng thời phân tích số liệu tài chính để đưa ra lời khuyên cá nhân hóa.
- **Thông báo thông minh (`ReminderWorker`):** Sử dụng `WorkManager` để tổng hợp thu chi thực tế trong ngày và gửi thông báo nhắc nhở hằng ngày.

---

## CHƯƠNG 5: KIỂM THỬ VÀ ĐÁNH GIÁ HỆ THỐNG

### 5.1. Bảng Test Case Kiểm thử thực tế
| Mã TC | Chức năng kiểm thử | Dữ liệu đầu vào | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC01 | Đăng ký tài khoản mới | Họ tên, Email, Mật khẩu >= 4 ký tự | Lưu thành công vào DB, chuyển về đăng nhập | Đăng ký thành công | **Pass** |
| TC02 | Đăng nhập tài khoản | Email & Mật khẩu đúng (đã mã hóa) | Xác thực thành công, vào Trang chủ | Vào app chính xác | **Pass** |
| TC03 | Thêm giao dịch Thu/Chi | Loại: Chi, Số tiền: 100k, Danh mục: Ăn uống | Cập nhật số dư, hiển thị trên danh sách | Cập nhật đúng số dư | **Pass** |
| TC04 | Quản lý Ngân sách | Đặt hạn mức 2.000.000đ danh mục Ăn uống | Tính toán chi tiêu, cảnh báo khi vượt 80% | Cảnh báo chính xác | **Pass** |
| TC05 | Biểu đồ Thống kê | Dữ liệu giao dịch thực tế trong tháng | Vẽ tỷ lệ % chuẩn xác trên Canvas | Hiển thị đúng tỷ lệ | **Pass** |

### 5.2. Đánh giá ưu nhược điểm
- **Ưu điểm:**
  - Giao diện hiện đại, bắt mắt, tuân thủ Material 3 và Jetpack Compose.
  - Tính năng đa dạng, đáp ứng toàn diện yêu cầu quản lý tài chính cá nhân.
  - Bảo mật tốt với mã hóa mật khẩu SHA-256 và phân tách dữ liệu đa người dùng.
- **Hạn chế:**
  - Chưa hỗ trợ đồng bộ dữ liệu trực tuyến qua đám mây (Cloud Server).

---

## CHƯƠNG 6: KẾT LUẬN VÀ HƯỚNG PHÁT TRIỂN

### 6.1. Kết luận
Đề tài **"Xây dựng và phát triển ứng dụng quản lý chi tiêu cá nhân – MoneyMate"** đã được hoàn thành xuất sắc, đáp ứng trọn vẹn các yêu cầu kỹ thuật và nghiệp vụ. Ứng dụng vận hành ổn định trên nền tảng Android, kết hợp hài hòa giữa công nghệ tiên tiến (Jetpack Compose, Room DB, MVVM) và các tính năng thông minh (Trợ lý AI, Biểu đồ Canvas, Thông báo WorkManager).

### 6.2. Hướng phát triển
- Tích hợp Firebase Cloud Firestore để đồng bộ dữ liệu đa thiết bị.
- Phát triển tính năng xuất báo cáo định dạng PDF chuyên nghiệp.
- Mở rộng hỗ trợ tính năng đa tiền tệ (Multi-currency).

---

## PHỤ LỤC: HƯỚNG DẪN SỬ DỤNG CHI TIẾT PHẦN MỀM MONEYMATE

### P.1. Giới thiệu Giao diện & Trải nghiệm Người dùng (UI/UX)
Phần mềm **MoneyMate** được thiết kế lấy cảm hứng từ phong cách Material 3 tối giản, sử dụng tông màu chủ đạo **Hồng pastel (`#F4A6B8`)** kết hợp nền kem nhẹ nhàng (`#FFF9F7`), mang lại cảm giác thân thiện, dễ chịu và hiện đại. Hệ thống điều hướng bằng **Bottom Navigation** giúp người dùng thao tác mượt mà chỉ bằng một tay giữa 5 tab chính.

### P.2. Hướng dẫn sử dụng các tính năng cốt lõi
1. **Màn hình Đăng nhập / Đăng ký:**
   - Khi mở app lần đầu, người dùng có thể đăng ký tài khoản mới (Mật khẩu được mã hóa SHA-256 an toàn) hoặc dùng tài khoản thử nghiệm có sẵn: `admin@moneymate.com` / `123456`.
2. **Màn hình Trang chủ:**
   - Xem nhanh số dư hiện tại, tổng thu, tổng chi của tháng.
   - Sử dụng **Trợ lý AI nhập nhanh**: Gõ trực tiếp câu lệnh tự nhiên (ví dụ: *"Ăn trưa 50k"*) -> Bấm "AI Thêm" để tự động ghi nhận vào CSDL.
3. **Màn hình Thêm giao dịch (+):**
   - Chọn loại Thu hoặc Chi, nhập số tiền, chọn danh mục và ghi chú, bấm "Lưu giao dịch".
4. **Màn hình Danh mục:**
   - Xem danh mục thu chi cố định và thêm/xóa danh mục tùy chỉnh trực tiếp.
5. **Màn hình Trợ lý AI (Chat):**
   - Trò chuyện thông minh, hỏi đáp về tình hình tài chính thực tế trong tháng hoặc các chủ đề đời sống, công nghệ.
6. **Màn hình Thống kê:**
   - Xem báo cáo tổng quan thu chi và quan sát **Biểu đồ tròn (Canvas)** phân bổ chi tiêu theo từng danh mục với các màu sắc pastel độc lập.
7. **Màn hình Cá nhân (Cài đặt):**
   - Đổi ảnh đại diện từ thư viện thiết bị, đổi tên, bật thông báo nhắc nhở hằng ngày (WorkManager) và đăng xuất tài khoản.
