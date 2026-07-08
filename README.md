# website-1

Full Phase 2 e-commerce implementation with Spring Boot + React + Razorpay + Docker.

## Stack

- Backend: Java 21, Spring Boot 3, Spring Security (JWT), JPA, PostgreSQL
- Frontend: React, Tailwind CSS, Framer Motion, Vite
- Infra: Docker, Docker Compose (postgres + backend + frontend)
- Payments: Razorpay order creation, signature verification, webhook verification

## Features

- Product listing APIs
- Auth (register/login) with JWT
- Cart CRUD APIs
- Order creation from cart with server-side total calculation
- Anti-tamper total validation (`expectedTotal` cross-check)
- Razorpay order generation from backend
- Payment verification API with signature check
- Razorpay webhook endpoint with signature verification
- Stock validation before order creation and stock deduction on successful payment
- Seeded test product: **Test Product**, price **₹1.00**, stock **>= 100**

## Backend configuration

`backend/src/main/resources/application.yml` uses env-based values.

Required payment properties:

- `RAZORPAY_KEY_ID`
- `RAZORPAY_KEY_SECRET`
- `RAZORPAY_WEBHOOK_SECRET`

Other important env vars:

- `SPRING_DATASOURCE_URL`
- `SPRING_DATASOURCE_USERNAME`
- `SPRING_DATASOURCE_PASSWORD`
- `JWT_SECRET`
- `APP_CORS_ORIGIN`

Copy `.env.example` to `.env` and update values.

## Run locally (without docker)

### Backend

```bash
cd backend
mvn spring-boot:run
```

Backend runs at `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend runs at `http://localhost:5173`.

## Run with Docker Compose

```bash
cp .env.example .env
# update Razorpay and secrets in .env
docker compose up --build
```

Services:

- Frontend: `http://localhost:5173`
- Backend: `http://localhost:8080`
- Postgres: `localhost:5432`

## Payment flow testing

1. Register/login in frontend.
2. Add **Test Product** to cart.
3. Go to checkout and submit shipping address.
4. Backend creates internal order + Razorpay order.
5. Razorpay checkout opens.
6. On success, frontend sends `razorpay_order_id`, `razorpay_payment_id`, `razorpay_signature` to `/api/payments/verify`.
7. Backend verifies signature and marks order paid, then deducts stock.
8. Webhook (`/api/payments/webhook/razorpay`) also verifies signature and processes capture event safely.

Use Razorpay test credentials and test cards in test mode.

## Default seeded admin

- Email: `admin@website1.local`
- Password: `Admin@123`

(For testing only; change in production.)
