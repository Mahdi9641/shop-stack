# ShopStack Monolith — Maven v2 (DB Users + Registration)

- Users در دیتابیس (JPA) + ثبت‌نام `/api/auth/register`
- Login با JWT از DB (نه InMemory)
- Endpoint `GET /api/products/**` عمومی
- `POST /api/orders` از کاربر لاگین‌شده استفاده می‌کند (نیازی به userId در بدنه نیست)
- Bootstrap ادمین/کاربر پیش‌فرض در startup

## Run
```bash
docker compose up -d   # Postgres + MinIO (در صورت نیاز، compose خودتان)
mvn clean package
java -jar target/shopstack-monolith-2.0.0.jar
```
Swagger: http://localhost:8080/swagger-ui/index.html

## Auth
- Register: `POST /api/auth/register { email, fullName, password }` → token
- Login:    `POST /api/auth/login { username, password }` → token
- Me:       `GET /api/auth/me`

ادمین‌های پیش‌فرض در startup:
- admin@shop.local / admin123 (ADMIN)
- user@shop.local / user123  (USER)


- Admin API: `/api/admin/users` (GET list, POST create, PATCH /{id}/role)
- Order API: `POST /api/orders` now reads user from JWT; بدنه فقط items.
