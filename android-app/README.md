# 📶 جيزي بلس (Djezzy Plus)

تطبيق Android لإدارة خدمات شبكة جيزي الجزائرية من هاتفك مباشرة.

## ✨ الميزات

| الميزة | الوصف |
|--------|-------|
| 🔐 تسجيل دخول OTP | تسجيل الدخول برقم هاتفك ورمز التحقق |
| 💰 عرض الرصيد | رصيدك الرئيسي وباقاتك النشطة |
| 🎁 2Go أسبوعية | تفعيل 2 جيغا أسبوعية مجاناً |
| 📦 13 عرض | عروض بيانات متنوعة من 30 إلى 4000 دج |
| 👥 دعوة صديق (MGM) | ادعُ صديقاً واحصل على 1GB مجاناً |
| 🔄 تحويل الشريحة | غيّر نوع اشتراكك بضغطة زر |

## 📱 لقطات الشاشة

> تطبيق بتصميم Material Design 3 مع ثيم أرجواني داكن.

## 🛠️ البناء

### المتطلبات
- Android Studio Hedgehog أو أحدث
- JDK 17+
- Android SDK 35

### الخطوات
```bash
git clone https://github.com/YOUR_USERNAME/djezzy-plus.git
cd djezzy-plus
./gradlew assembleDebug
```

سيُنشأ APK في: `app/build/outputs/apk/debug/`

## 🤖 GitHub Actions

يتم بناء APK تلقائياً عند كل push إلى main. يمكن تحميله من تبويب **Actions → Artifacts**.

## 📡 API

يستخدم التطبيق API جيزي الرسمي:
- **Base URL**: `https://apim.djezzy.dz/mobile-api`
- **Auth**: OAuth2 بـ OTP عبر رقم الهاتف

## ⚙️ التقنيات

- **Kotlin** — لغة البرمجة
- **Jetpack Compose** — واجهة المستخدم
- **Material Design 3** — نظام التصميم
- **Retrofit 2** — طلبات الشبكة
- **OkHttp 3** — HTTP Client
- **Jetpack DataStore** — حفظ التوكن
- **Navigation Compose** — التنقل بين الشاشات
- **Kotlin Coroutines** — العمليات غير المتزامنة
- **ViewModel + StateFlow** — إدارة الحالة

## 📂 هيكل المشروع

```
app/src/main/java/com/djezzy/app/
├── data/
│   ├── api/          — Retrofit services
│   ├── models/       — Data models & Offers list
│   ├── repository/   — Business logic & API calls
│   └── local/        — Token & Cooldown managers
├── ui/
│   ├── auth/         — Login & OTP screens
│   ├── home/         — Dashboard screen
│   ├── offers/       — Offers screen
│   ├── mgm/          — Invite friend screen
│   ├── migration/    — Sim migration screen
│   ├── account/      — Account screen
│   ├── components/   — Reusable UI components
│   └── theme/        — Colors, typography, theme
├── viewmodel/        — AuthViewModel & HomeViewModel
└── MainActivity.kt   — App entry point & navigation
```

## 📝 الترخيص

MIT License
