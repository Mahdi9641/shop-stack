# ShopStack Frontend v3 (ثبت‌نام + UX بهتر)

- اضافه شد: صفحهٔ ثبت‌نام `/register` (اتصال به `/api/auth/register`)
- Orders دیگر `userId` نمی‌فرستد؛ بک‌اند کاربر را از JWT تشخیص می‌دهد
- همان تم نسخه v2 با بهبود ناوبری (دکمه ثبت‌نام در نوار بالا)

## راه‌اندازی
```bash
cp .env.example .env
npm i
npm run dev
# http://localhost:5173
```
