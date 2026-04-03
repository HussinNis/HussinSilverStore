# حسين للفضيات — Hussein Silver Store
### تطبيق أندرويد احترافي لمتجر الفضة

---

## 📱 نظرة عامة

تطبيق أندرويد متكامل لمتجر فضيات يشمل:
- ✅ سعر أونصة الفضة العالمي (مباشر، يتحدث كل 60 ثانية)
- ✅ تسجيل دخول / إنشاء حساب (Firebase Auth)
- ✅ سبائك وأونصات فضة (إيطالية، فرنسية، سويسرية)
- ✅ اكسسوارات (خواتم، أساور، سلاسل)
- ✅ حاسبة سعر الفضة بالجرام + هامش 10%
- ✅ سلة مشتريات كاملة (Firebase Firestore)
- ✅ واجهة عربية RTL فاخرة (الوضع الداكن)

---

## 🚀 خطوات الإعداد

### 1. Firebase Setup

```
1. افتح https://console.firebase.google.com
2. أنشئ مشروعاً جديداً باسم: hussein-silver-store
3. أضف تطبيق Android باسم الحزمة: com.hussein.silverstore
4. حمّل google-services.json واستبدل الملف الموجود في: app/google-services.json
5. فعّل Authentication > Sign-in method > Email/Password
6. فعّل Firestore Database (Start in test mode أو production)
7. انسخ محتوى firestore.rules إلى Firestore > Rules
```

### 2. Silver Price API

افتح `app/src/main/java/.../network/ApiClient.java` واختر أحد الخيارات:

| الخيار | الـ API | مجاني؟ | مفتاح مطلوب؟ |
|--------|---------|---------|--------------|
| OPTION_A | metals.live | ✅ نعم | ❌ لا |
| OPTION_B | exchangerate-api.com | ✅ (محدود) | ✅ نعم |
| OPTION_C | metals-api.com | ✅ (محدود) | ✅ نعم |

**الأسهل للبدء:** `OPTION_A` لا يحتاج مفتاح.

### 3. الخط (IBM Plex Arabic)

حمّل الخط من Google Fonts: https://fonts.google.com/specimen/IBM+Plex+Arabic

ضع الملفات في `app/src/main/res/font/`:
```
ibm_plex_arabic_regular.ttf
ibm_plex_arabic_medium.ttf
ibm_plex_arabic_bold.ttf
```

### 4. التشغيل

```bash
# في Android Studio:
1. افتح المجلد HusseinSilverStore
2. انتظر Gradle Sync
3. شغّل على جهاز أو محاكي (API 24+)
```

---

## 📁 هيكل المشروع

```
app/src/main/java/com/hussein/silverstore/
├── activities/
│   ├── SplashActivity.java       — شاشة البداية
│   ├── WelcomeActivity.java      — شاشة الترحيب
│   ├── LoginActivity.java        — تسجيل الدخول
│   ├── RegisterActivity.java     — إنشاء حساب
│   ├── MainActivity.java         — المتجر الرئيسي + سعر الفضة
│   ├── BullionActivity.java      — السبائك والأونصات
│   ├── AccessoriesActivity.java  — الاكسسوارات
│   ├── CalculatorActivity.java   — حاسبة السعر
│   └── CartActivity.java         — سلة المشتريات
├── adapters/
│   ├── ProductAdapter.java       — عرض المنتجات
│   └── CartAdapter.java          — عرض السلة
├── models/
│   ├── Product.java              — نموذج المنتج
│   ├── CartItem.java             — نموذج عنصر السلة
│   ├── User.java                 — نموذج المستخدم
│   └── SilverPriceResponse.java  — نموذج استجابة API السعر
├── firebase/
│   ├── AuthManager.java          — إدارة المصادقة
│   └── FirestoreManager.java     — قراءة/كتابة Firestore
├── network/
│   ├── ApiClient.java            — إعداد Retrofit
│   ├── SilverPriceApi.java       — واجهة API الفضة
│   └── SilverPriceManager.java   — إدارة جلب السعر وتحديثه
└── utils/
    ├── FormatUtils.java          — تنسيق الأسعار والأوزان
    └── ValidationUtils.java      — التحقق من المدخلات
```

---

## 🎨 نظام التصميم

| العنصر | القيمة |
|--------|--------|
| الخلفية الرئيسية | `#0A0A0F` |
| البطاقات | `#12121A` |
| الفضي الرئيسي | `#C8D8E8` |
| الذهبي (الأسعار) | `#D4AF6A` |
| نص رئيسي | `#F0F4F8` |
| خط | IBM Plex Arabic |
| الاتجاه | RTL عربي |

---

## ⚙️ المعادلات المستخدمة

```
1 Troy Ounce = 31.1034768 grams

سعر الجرام = سعر الأونصة ÷ 31.1034768

المبلغ الخام = عدد الجرامات × سعر الجرام

هامش الربح = المبلغ الخام × 10%

الإجمالي النهائي = المبلغ الخام + هامش الربح
```

---

## 🔥 Firestore Schema

```
products/ {productId}
  ├── name: String
  ├── category: "bullion" | "accessory"
  ├── weightGrams: Number
  ├── origin: String
  └── active: Boolean

users/ {userId}
  ├── userId: String
  ├── email: String
  ├── name: String
  └── createdAt: Timestamp

carts/ {userId}
  └── items/ {productId}
        ├── productId: String
        ├── name: String
        ├── qty: Number
        ├── weightGrams: Number
        ├── category: String
        ├── pricePerGram: Number
        └── isWeightOrder: Boolean
```

---

## 📦 Dependencies

| المكتبة | الإصدار | الاستخدام |
|---------|---------|-----------|
| Firebase Auth | BOM 32.7 | تسجيل الدخول |
| Firestore | BOM 32.7 | قاعدة البيانات |
| Retrofit2 | 2.9.0 | طلبات HTTP |
| OkHttp Logging | 4.12 | تصحيح الأخطاء |
| Material Components | 1.11.0 | واجهة المستخدم |
| RecyclerView | 1.3.2 | عرض القوائم |
| Lottie | 6.3.0 | الرسوم المتحركة |
| Glide | 4.16.0 | تحميل الصور |

---

## 📝 ملاحظات للمطور

- البيانات الابتدائية (seed) تُضاف تلقائياً عند أول تشغيل إذا كانت `products` فارغة
- آخر سعر للفضة يُحفظ في `SharedPreferences` للعرض عند انقطاع الإنترنت
- السلة مرتبطة بالمستخدم عبر Firebase UID
- واجهة RTL مفعّلة عبر `android:supportsRtl="true"` في الـ Manifest

---

*بُني بـ ❤️ — Hussein Silver Store v1.0*
