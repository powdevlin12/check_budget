# PRD – Ứng dụng Quản lý Ngân sách Cá nhân
**"MoneyFlow" – Budget Planning App**

> **Stack:** Android · Jetpack Compose · Room Database · Kotlin · MVVM + Clean Architecture

---

## 1. Tổng quan sản phẩm

### 1.1 Mục tiêu

Xây dựng ứng dụng Android quản lý tài chính cá nhân theo hướng **Budget Planning** (lập kế hoạch ngân sách chủ động) thay vì chỉ ghi chép thu chi thụ động. Triết lý cốt lõi:

> **"Tiền còn lại được phép tiêu"** – thay vì hiển thị tổng số dư, app tính toán chính xác số tiền người dùng _thực sự_ có thể dùng sau khi đã trừ mọi cam kết tài chính.

### 1.2 Đối tượng người dùng

- Người đi làm, thu nhập ổn định 10–30 triệu/tháng
- Muốn kiểm soát chi tiêu nhưng không muốn nhập liệu phức tạp
- Người mới bắt đầu học cách quản lý tài chính cá nhân

### 1.3 Phạm vi MVP

| Nhóm tính năng | MVP | Phase 2 |
|---|---|---|
| Onboarding & Thiết lập | ✅ | – |
| Thu nhập & Chi cố định | ✅ | – |
| Chia quỹ tự động | ✅ | – |
| Ghi giao dịch nhanh | ✅ | – |
| Theo dõi ngân sách realtime | ✅ | – |
| Cảnh báo thông minh | ✅ | – |
| Báo cáo & biểu đồ | ✅ | – |
| Mục tiêu tài chính | ✅ | – |
| Subscription Tracker | ✅ | – |
| Gamification | – | ✅ |
| AI phân loại giao dịch | – | ✅ |
| Widget Quick Add | – | ✅ |
| Multi-currency | – | ✅ |
| Export Excel/PDF | – | ✅ |
| Split Bill | – | ✅ |

---

## 2. Kiến trúc kỹ thuật

### 2.1 Tech Stack

```
Language        : Kotlin
UI              : Jetpack Compose (Material 3)
Architecture    : MVVM + Clean Architecture (Domain / Data / Presentation)
Database        : Room (SQLite)
DI              : Hilt
Async           : Kotlin Coroutines + Flow
Navigation      : Navigation Compose
Charts          : Vico (Jetpack Compose charts)
Notifications   : WorkManager + NotificationManager
Date/Time       : java.time (API 26+)
Min SDK         : 26 (Android 8.0)
Target SDK      : 35
```

### 2.2 Cấu trúc thư mục

```
com.moneyflow/
├── data/
│   ├── local/
│   │   ├── dao/           # Room DAOs
│   │   ├── entity/        # Room Entities
│   │   └── AppDatabase.kt
│   ├── repository/        # Repository implementations
│   └── mapper/            # Entity ↔ Domain model mappers
├── domain/
│   ├── model/             # Domain models
│   ├── repository/        # Repository interfaces
│   └── usecase/           # Use cases
├── presentation/
│   ├── screen/            # Compose screens
│   ├── component/         # Reusable composables
│   ├── viewmodel/         # ViewModels
│   └── theme/             # Theme, Color, Typography
├── worker/                # WorkManager workers (notifications)
└── di/                    # Hilt modules
```

---

## 3. Database Schema (Room)

### 3.1 Bảng `income_sources`

```sql
CREATE TABLE income_sources (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL,           -- "Lương chính", "Freelance", "Thưởng"
    type        TEXT NOT NULL,           -- SALARY | SIDE_JOB | BONUS | OTHER
    amount      REAL NOT NULL,
    currency    TEXT DEFAULT 'VND',
    is_active   INTEGER DEFAULT 1,
    created_at  INTEGER NOT NULL         -- epoch millis
);
```

### 3.2 Bảng `fixed_expenses`

```sql
CREATE TABLE fixed_expenses (
    id               INTEGER PRIMARY KEY AUTOINCREMENT,
    name             TEXT NOT NULL,      -- "Tiền nhà", "Điện nước"
    category_id      INTEGER NOT NULL,
    amount           REAL NOT NULL,
    payment_day      INTEGER NOT NULL,   -- ngày trong tháng (1-31)
    is_recurring     INTEGER DEFAULT 1,
    notify_days_before INTEGER DEFAULT 3,
    wallet_id        INTEGER,            -- FK → wallets
    is_active        INTEGER DEFAULT 1,
    created_at       INTEGER NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (wallet_id) REFERENCES wallets(id)
);
```

### 3.3 Bảng `budget_funds` (Các quỹ ngân sách)

```sql
CREATE TABLE budget_funds (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT NOT NULL,       -- "Ăn uống", "Giải trí", "Tiết kiệm"
    icon            TEXT NOT NULL,       -- Material icon name
    color           TEXT NOT NULL,       -- hex color
    percentage      REAL NOT NULL,       -- % của tiền còn lại sau chi cố định
    allocated_amount REAL DEFAULT 0,     -- số tiền được phân bổ tháng này
    spent_amount    REAL DEFAULT 0,      -- đã tiêu trong tháng
    month           INTEGER NOT NULL,    -- YYYYMM
    is_custom       INTEGER DEFAULT 0,
    sort_order      INTEGER DEFAULT 0
);
```

### 3.4 Bảng `wallets`

```sql
CREATE TABLE wallets (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL,       -- "Tiền mặt", "Vietcombank", "Momo"
    type        TEXT NOT NULL,       -- CASH | BANK | E_WALLET | SAVINGS | INVESTMENT
    icon        TEXT NOT NULL,
    color       TEXT NOT NULL,
    balance     REAL DEFAULT 0,
    currency    TEXT DEFAULT 'VND',
    is_active   INTEGER DEFAULT 1,
    sort_order  INTEGER DEFAULT 0,
    created_at  INTEGER NOT NULL
);
```

### 3.5 Bảng `transactions`

```sql
CREATE TABLE transactions (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    amount          REAL NOT NULL,
    type            TEXT NOT NULL,       -- EXPENSE | INCOME | TRANSFER
    category_id     INTEGER,
    fund_id         INTEGER,             -- FK → budget_funds
    from_wallet_id  INTEGER,             -- FK → wallets
    to_wallet_id    INTEGER,             -- FK → wallets (dùng cho TRANSFER)
    note            TEXT,
    date            INTEGER NOT NULL,    -- epoch millis
    is_recurring    INTEGER DEFAULT 0,
    recurring_id    INTEGER,             -- FK → recurring_templates
    created_at      INTEGER NOT NULL,
    FOREIGN KEY (category_id) REFERENCES categories(id),
    FOREIGN KEY (fund_id) REFERENCES budget_funds(id),
    FOREIGN KEY (from_wallet_id) REFERENCES wallets(id),
    FOREIGN KEY (to_wallet_id) REFERENCES wallets(id)
);
```

### 3.6 Bảng `categories`

```sql
CREATE TABLE categories (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL,
    icon        TEXT NOT NULL,
    color       TEXT NOT NULL,
    type        TEXT NOT NULL,   -- EXPENSE | INCOME | BOTH
    is_default  INTEGER DEFAULT 0,
    parent_id   INTEGER          -- cho phép sub-category
);
```

> **Default categories (EXPENSE):** Ăn uống 🍜, Cafe ☕, Di chuyển 🚗, Mua sắm 🛍, Giải trí 🎮, Sức khỏe 💊, Giáo dục 📚, Du lịch ✈️, Gia đình 👨‍👩‍👧, Khác 📦

### 3.7 Bảng `financial_goals`

```sql
CREATE TABLE financial_goals (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT NOT NULL,       -- "Mua MacBook", "Du lịch Nhật"
    icon            TEXT NOT NULL,
    target_amount   REAL NOT NULL,
    current_amount  REAL DEFAULT 0,
    deadline        INTEGER,             -- epoch millis
    monthly_saving  REAL DEFAULT 0,      -- tính tự động
    wallet_id       INTEGER,             -- quỹ riêng cho mục tiêu này
    is_completed    INTEGER DEFAULT 0,
    created_at      INTEGER NOT NULL,
    FOREIGN KEY (wallet_id) REFERENCES wallets(id)
);
```

### 3.8 Bảng `subscriptions`

```sql
CREATE TABLE subscriptions (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT NOT NULL,       -- "Netflix", "Spotify"
    icon            TEXT NOT NULL,
    amount          REAL NOT NULL,
    billing_cycle   TEXT NOT NULL,       -- MONTHLY | YEARLY | WEEKLY
    next_billing    INTEGER NOT NULL,    -- epoch millis
    category_id     INTEGER,
    wallet_id       INTEGER,
    notify_days_before INTEGER DEFAULT 3,
    is_active       INTEGER DEFAULT 1,
    created_at      INTEGER NOT NULL
);
```

### 3.9 Bảng `recurring_templates`

```sql
CREATE TABLE recurring_templates (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    name            TEXT NOT NULL,
    amount          REAL NOT NULL,
    type            TEXT NOT NULL,
    category_id     INTEGER,
    wallet_id       INTEGER,
    frequency       TEXT NOT NULL,   -- DAILY | WEEKLY | MONTHLY | YEARLY
    start_date      INTEGER NOT NULL,
    end_date        INTEGER,
    is_active       INTEGER DEFAULT 1
);
```

### 3.10 Bảng `user_settings`

```sql
CREATE TABLE user_settings (
    key     TEXT PRIMARY KEY,
    value   TEXT NOT NULL
);
-- Keys: currency, budget_reset_day, default_wallet_id, theme, onboarding_done, ...
```

---

## 4. Chi tiết tính năng

---

### Feature 1 – Onboarding (Thiết lập ban đầu)

**Màn hình:** `OnboardingScreen`

**Flow 3 bước:**

```
Bước 1: Nhập thu nhập
  → Lương chính (bắt buộc)
  → Thêm nguồn thu nhập phụ (optional)
  → Tổng thu nhập hiển thị realtime

Bước 2: Nhập khoản chi cố định
  → Gợi ý mặc định: Tiền nhà, Điện nước, Internet, Tiền ăn, Trả góp
  → Nhập tên + số tiền + ngày thanh toán
  → Tổng chi cố định hiển thị realtime

Bước 3: Chọn phương án chia quỹ
  → Preset: "50/30/20 Rule" (Thiết yếu/Muốn/Tiết kiệm)
  → Preset: "Cân bằng" (Ăn uống 40%, Tiết kiệm 20%, Giải trí 20%, Đầu tư 10%, Dự phòng 10%)
  → Custom: Người dùng tự nhập %
```

**Validation:**
- Tổng % các quỹ phải = 100%
- Tổng chi cố định không được vượt thu nhập
- Cảnh báo nếu > 80% thu nhập dành cho chi cố định

---

### Feature 2 – Home Screen

**Màn hình:** `HomeScreen`

**Layout (top → bottom):**

```
┌─────────────────────────────────┐
│  Tháng 5/2026          ⚙️       │
│                                 │
│  💰 Còn lại để tiêu             │
│      2,400,000 ₫                │
│  (sau khi trừ tất cả cam kết)   │
├─────────────────────────────────┤
│  Hôm nay: -320,000 ₫            │
│  Tuần này: -1,450,000 ₫         │
├─────────────────────────────────┤
│  🔴 Quỹ Cafe  ████████░░  82%   │
│  🟡 Giải trí  ██████░░░░  61%   │
│  🟢 Ăn uống   ████░░░░░░  41%   │
├─────────────────────────────────┤
│  📅 Chi cố định sắp tới         │
│  • Điện nước – 15/5 – 450k      │
│  • Netflix – 18/5 – 180k        │
├─────────────────────────────────┤
│  + Thêm giao dịch (FAB)         │
└─────────────────────────────────┘
```

**Logic tính "Còn lại để tiêu":**
```
Còn lại = Tổng thu nhập tháng
         - Tổng chi cố định tháng
         - Tổng đã chi trong các quỹ (transactions tháng này)
```

---

### Feature 3 – Ghi giao dịch nhanh

**Màn hình:** `AddTransactionScreen` (Bottom Sheet hoặc Full Screen)

**UX Flow:**

```
1. Nhập số tiền (numpad lớn, rõ ràng)
2. Gõ ghi chú → App gợi ý category tự động (rule-based MVP)
3. Chọn category (grid icon, có search)
4. Chọn quỹ / ví nguồn
5. Chọn ngày (default: hôm nay)
6. Lưu → Animation xác nhận
```

**Rule-based category gợi ý (MVP):**

| Từ khóa | Category |
|---|---|
| cafe, coffee, highlands, trung nguyên, phúc long | Cafe ☕ |
| cơm, phở, bún, ăn, grab food, shopeefood | Ăn uống 🍜 |
| xăng, grab, taxi, xe | Di chuyển 🚗 |
| shopee, tiki, lazada, mua | Mua sắm 🛍 |
| điện, nước, internet, fpt | Tiện ích 💡 |
| thuốc, bệnh viện, khám | Sức khỏe 💊 |

**Transaction types:**
- **Chi tiêu** (từ quỹ / ví)
- **Thu nhập** (vào ví)
- **Chuyển tiền** (ví này → ví kia)

---

### Feature 4 – Quản lý Quỹ (Budget Funds)

**Màn hình:** `FundsScreen`

**Mỗi quỹ hiển thị:**

```
┌──────────────────────────────────┐
│  🍜 Ăn uống                      │
│  Đã dùng 2,100,000 / 3,000,000 ₫│
│  ████████████░░░░░  70%          │  ← xanh
│  Còn lại: 900,000 ₫              │
└──────────────────────────────────┘

┌──────────────────────────────────┐
│  ☕ Cafe                          │
│  Đã dùng 820,000 / 500,000 ₫    │
│  ████████████████████  164%      │  ← đỏ (vượt)
│  Vượt: 320,000 ₫                 │
└──────────────────────────────────┘
```

**Màu progress bar:**
- `< 70%` → Xanh lá (`#4CAF50`)
- `70–90%` → Vàng (`#FF9800`)
- `> 90%` → Đỏ (`#F44336`)
- `> 100%` → Đỏ đậm + animation rung nhẹ

**Thao tác:**
- Tap quỹ → Xem danh sách giao dịch của quỹ đó
- Long press → Edit tên, %, màu, icon
- Swipe → Xóa quỹ (chỉ quỹ custom)
- FAB → Thêm quỹ mới

---

### Feature 5 – Subscription Tracker

**Màn hình:** `SubscriptionsScreen`

**Hiển thị:**

```
Tổng subscription/tháng: 890,000 ₫
Tổng subscription/năm:  10,680,000 ₫

┌─────────────────────────────────┐
│  🎬 Netflix          180,000/th │
│  Gia hạn: 18/05/2026     🔔 3d  │
├─────────────────────────────────┤
│  🎵 Spotify          59,000/th  │
│  Gia hạn: 22/05/2026     🔔     │
├─────────────────────────────────┤
│  🤖 ChatGPT Plus     429,000/th │
│  Gia hạn: 01/06/2026     🔔     │
└─────────────────────────────────┘
```

**Notification:** WorkManager chạy daily, kiểm tra subscription nào đến hạn trong `notify_days_before` ngày → Push notification.

---

### Feature 6 – Mục tiêu tài chính

**Màn hình:** `GoalsScreen`

**Mỗi mục tiêu:**

```
┌────────────────────────────────────┐
│  💻 Mua MacBook Pro                │
│  15,000,000 / 32,000,000 ₫        │
│  ████████░░░░░░░░░░░  47%         │
│  Deadline: 01/12/2026              │
│  Cần tiết kiệm: 2,450,000 ₫/tháng │
└────────────────────────────────────┘
```

**Logic tính monthly_saving:**
```kotlin
val monthsLeft = ChronoUnit.MONTHS.between(LocalDate.now(), deadline)
val remaining = targetAmount - currentAmount
val monthlySaving = if (monthsLeft > 0) remaining / monthsLeft else remaining
```

**Tính năng:**
- Nạp tiền vào mục tiêu (ghi transaction loại TRANSFER vào wallet của goal)
- Đánh dấu hoàn thành → Animation confetti
- Gợi ý: "Nếu tiết kiệm thêm 200k/tháng, bạn đạt mục tiêu sớm hơn 2 tháng"

---

### Feature 7 – Cảnh báo thông minh

**Loại cảnh báo:**

| Trigger | Message |
|---|---|
| Quỹ đạt 85% | "⚠️ Quỹ Giải trí đã dùng 85% – còn 150,000 ₫" |
| Quỹ vượt 100% | "🔴 Quỹ Cafe đã vượt ngân sách 320,000 ₫" |
| Chi tuần này > tuần trước 30% | "📊 Chi tiêu tuần này cao hơn tuần trước 30%" |
| Còn tiền dư cuối tháng | "💡 Bạn có thể tiết kiệm thêm 1,200,000 ₫ nếu giữ mức chi hiện tại" |
| Subscription sắp hạn | "🔔 Netflix gia hạn sau 3 ngày – 180,000 ₫" |
| Chi cố định sắp đến hạn | "📅 Tiền nhà đến hạn ngày 20/05 – 4,000,000 ₫" |

**Implementation:** Alerts tính trong ViewModel, hiển thị dưới dạng Card trên Home hoặc Push Notification (WorkManager).

---

### Feature 8 – Báo cáo & Thống kê

**Màn hình:** `ReportsScreen`

**Tab:**
1. **Tổng quan** – Income vs Expense tháng này, số dư
2. **Theo danh mục** – Pie chart + danh sách % từng category
3. **Xu hướng** – Line chart 6 tháng gần nhất
4. **So sánh** – Bar chart tháng này vs tháng trước

**Thư viện chart:** `com.patrykandpatrick.vico:compose:2.x`

**Bộ lọc thời gian:** Tuần / Tháng / Quý / Năm / Tùy chỉnh

---

### Feature 9 – Envelope Budget (Chi tiết quỹ)

**Màn hình:** `FundDetailScreen`

Khi tap vào 1 quỹ:

```
☕ Cafe – Tháng 5/2026
Ngân sách: 500,000 ₫
Đã dùng:   820,000 ₫  (vượt 320,000 ₫)

📋 Giao dịch:
─────────────────────────
14/05  Highlands       55,000 ₫
13/05  Phúc Long       45,000 ₫
12/05  The Coffee House 65,000 ₫
...
```

---

### Feature 10 – Calendar View

**Màn hình:** `CalendarScreen`

- Hiển thị calendar tháng
- Mỗi ngày có dot màu: xanh (ít), vàng (trung bình), đỏ (nhiều)
- Tap ngày → Xem giao dịch ngày đó
- Heatmap: ngày càng đỏ = chi càng nhiều

---

## 5. Navigation Graph

```
NavGraph
├── OnboardingGraph (hiển thị lần đầu)
│   ├── OnboardingIncomeScreen
│   ├── OnboardingFixedExpenseScreen
│   └── OnboardingFundsScreen
│
└── MainGraph (BottomNavigation)
    ├── HomeScreen
    │   └── AddTransactionSheet (modal)
    ├── FundsScreen
    │   └── FundDetailScreen
    ├── ReportsScreen
    │   └── TransactionListScreen
    ├── GoalsScreen
    │   └── GoalDetailScreen
    └── MoreScreen
        ├── WalletsScreen
        ├── SubscriptionsScreen
        ├── CalendarScreen
        ├── RecurringTransactionsScreen
        ├── CategoriesScreen
        └── SettingsScreen
```

---

## 6. Domain Use Cases

```kotlin
// Thu nhập
GetTotalMonthlyIncomeUseCase
AddIncomeSourceUseCase
UpdateIncomeSourceUseCase

// Chi cố định
GetFixedExpensesUseCase
AddFixedExpenseUseCase
GetUpcomingFixedExpensesUseCase  // cho Home widget

// Quỹ
GetBudgetFundsUseCase
CalculateFundAllocationsUseCase  // phân bổ % sau khi trừ chi cố định
UpdateFundSpentAmountUseCase

// Giao dịch
AddTransactionUseCase
GetTransactionsByFundUseCase
GetTransactionsByDateRangeUseCase
SuggestCategoryUseCase          // rule-based

// Dashboard
GetDashboardSummaryUseCase      // "Còn lại để tiêu" + alerts
GetWeeklyComparisonUseCase

// Mục tiêu
AddGoalUseCase
CalculateGoalProgressUseCase
ContributeToGoalUseCase

// Subscription
GetActiveSubscriptionsUseCase
GetUpcomingRenewalsUseCase
CalculateTotalSubscriptionCostUseCase

// Báo cáo
GetMonthlyReportUseCase
GetCategoryBreakdownUseCase
GetTrendDataUseCase
```

---

## 7. ViewModel State (UI State pattern)

```kotlin
// HomeViewModel
data class HomeUiState(
    val spendableAmount: Long = 0,       // "Còn lại để tiêu"
    val totalIncome: Long = 0,
    val totalFixedExpense: Long = 0,
    val todaySpent: Long = 0,
    val weekSpent: Long = 0,
    val funds: List<FundSummary> = emptyList(),
    val alerts: List<SmartAlert> = emptyList(),
    val upcomingPayments: List<UpcomingPayment> = emptyList(),
    val isLoading: Boolean = false
)

data class FundSummary(
    val id: Long,
    val name: String,
    val icon: String,
    val color: String,
    val allocatedAmount: Long,
    val spentAmount: Long,
    val percentage: Float,           // spentAmount / allocatedAmount
    val status: FundStatus           // OK | WARNING | DANGER | EXCEEDED
)

enum class FundStatus { OK, WARNING, DANGER, EXCEEDED }
```

---

## 8. WorkManager Jobs

| Job | Trigger | Mô tả |
|---|---|---|
| `FixedExpenseReminderWorker` | Daily 8:00 AM | Kiểm tra chi cố định đến hạn trong X ngày |
| `SubscriptionReminderWorker` | Daily 9:00 AM | Kiểm tra subscription sắp gia hạn |
| `WeeklyReportWorker` | Mỗi Chủ nhật 20:00 | Tóm tắt chi tiêu tuần |
| `MonthlyResetWorker` | Ngày reset hàng tháng | Reset quỹ tháng mới, phân bổ lại |
| `SmartAlertWorker` | Daily 10:00 AM | Cảnh báo thông minh (vượt quỹ, xu hướng) |

---

## 9. Màn hình & Wireframe mô tả

### 9.1 HomeScreen
- **Header:** Tên tháng + icon cài đặt
- **Hero card:** "Còn lại để tiêu" – số lớn, màu nổi bật
- **Stats row:** Hôm nay / Tuần này
- **Fund cards:** Horizontal scroll hoặc vertical list với progress bar
- **Alerts section:** Nếu có alert
- **Upcoming payments:** List nhỏ
- **FAB:** "+" thêm giao dịch nhanh

### 9.2 AddTransactionSheet
- **Amount input:** Số to, numpad
- **Note field:** TextField + chip gợi ý category
- **Category grid:** 4 cột, icon + tên
- **Fund selector:** Dropdown
- **Wallet selector:** Dropdown
- **Date picker:** Default hôm nay
- **Save button**

### 9.3 FundsScreen
- **Header summary:** Tổng đã chi / Tổng ngân sách tháng
- **Fund list:** Card có progress bar màu động
- **FAB:** Thêm quỹ custom

### 9.4 ReportsScreen
- **Period selector:** Tabs (Tuần / Tháng / Năm)
- **Summary cards:** Thu / Chi / Tiết kiệm
- **Pie chart:** Category breakdown
- **Line chart:** Xu hướng 6 tháng
- **Transaction list:** Có thể lọc theo category

---

## 10. Thứ tự phát triển (Sprint Plan)

### Sprint 1 – Nền tảng (1 tuần)
- [ ] Setup project (Hilt, Room, Compose, Navigation)
- [ ] Tạo toàn bộ Room entities + DAOs
- [ ] Repository + basic Use Cases
- [ ] Theme (Material 3, màu sắc, typography)

### Sprint 2 – Onboarding & Core (1 tuần)
- [ ] OnboardingScreen (3 bước)
- [ ] Income setup
- [ ] Fixed expense setup
- [ ] Fund allocation logic

### Sprint 3 – Home & Transactions (1 tuần)
- [ ] HomeScreen với spendable amount
- [ ] AddTransactionSheet
- [ ] Rule-based category suggestion
- [ ] Fund progress bars

### Sprint 4 – Wallets & Goals (1 tuần)
- [ ] WalletsScreen + CRUD
- [ ] GoalsScreen + progress calculation
- [ ] Transfer between wallets

### Sprint 5 – Reports & Subscriptions (1 tuần)
- [ ] ReportsScreen với Vico charts
- [ ] SubscriptionsScreen
- [ ] WorkManager notifications

### Sprint 6 – Polish (1 tuần)
- [ ] Smart alerts
- [ ] Calendar view
- [ ] Recurring transactions
- [ ] Edge cases & bug fixes
- [ ] Performance optimization

---

## 11. Các điểm cần lưu ý khi implement

### 11.1 Xử lý tiền tệ
```kotlin
// Luôn lưu dưới dạng Long (đơn vị: đồng, không dùng Float/Double)
// Hiển thị: format với NumberFormat
val formatter = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
formatter.currency = Currency.getInstance("VND")
```

### 11.2 Reset quỹ hàng tháng
- Quỹ được reset vào ngày `budget_reset_day` (user setting, default ngày 1)
- `MonthlyResetWorker` tạo bản ghi mới cho tháng mới, copy % từ tháng trước
- Lịch sử tháng cũ vẫn giữ nguyên

### 11.3 Logic phân bổ quỹ
```kotlin
fun calculateFundAllocations(
    totalIncome: Long,
    fixedExpenses: Long,
    funds: List<BudgetFund>
): Map<Long, Long> {
    val available = totalIncome - fixedExpenses
    return funds.associate { fund ->
        fund.id to (available * fund.percentage / 100).toLong()
    }
}
```

### 11.4 "Còn lại để tiêu" realtime
```kotlin
// Collect từ Flow, tính mỗi khi có transaction mới
val spendableAmount: StateFlow<Long> = combine(
    totalIncomeFlow,
    totalFixedExpenseFlow,
    totalSpentThisMonthFlow
) { income, fixed, spent ->
    income - fixed - spent
}.stateIn(viewModelScope, SharingStarted.Lazily, 0L)
```

---

## 12. Định nghĩa Done (DoD)

- [ ] Tất cả Room migrations có test
- [ ] ViewModels có unit test cho business logic
- [ ] Không crash trên rotation
- [ ] Dark mode support
- [ ] Accessibility: content description cho icon
- [ ] Dữ liệu mẫu cho first launch (demo mode)
- [ ] Không dùng network – hoàn toàn offline

---

*PRD version 1.0 – MoneyFlow App – May 2026*
