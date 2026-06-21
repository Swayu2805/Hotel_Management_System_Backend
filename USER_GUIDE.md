# 📘 User Guide — Hotel Management System API

This guide walks through every API endpoint in the system using Postman, in the order needed to complete a full booking journey: **Register → Login → Hotel → Inventory → Booking → Payment → Notification**.

> All requests below go through the **API Gateway** at `http://localhost:8080`. Start your services first (see `README.md`), then open Postman (Desktop app).

---

## 0. Setup in Postman

For every request **except** register/login:
1. Open the **Headers** tab
2. Add a header:
   - **Key:** `Authorization`
   - **Value:** `Bearer <your_token>` (the token you got from login)

For request bodies:
1. Open the **Body** tab → select **raw** → choose **JSON** from the dropdown

---

## 1️⃣ User Service — Auth

### Register
```
POST http://localhost:8080/api/users/register
```
Body:
```json
{
  "username": "Swayam",
  "email": "swayam@example.com",
  "password": "yourpassword"
}
```
Response:
```json
{
  "token": "eyJhbGci...",
  "username": "Swayam",
  "email": "swayam@example.com",
  "role": "ROLE_CUSTOMER",
  "message": "User registered successfully!"
}
```
📌 **Save the `token`** — you'll need it for every other request.

### Login
```
POST http://localhost:8080/api/users/login
```
Body:
```json
{
  "email": "swayam@example.com",
  "password": "yourpassword"
}
```

### Get Profile
```
GET http://localhost:8080/api/users/profile/{id}
```

### Update Profile
```
PUT http://localhost:8080/api/users/profile/{id}
```
Body: same shape as register.

### Health Check
```
GET http://localhost:8080/api/users/health
```

---

## 2️⃣ Hotel Service

### Create Hotel
```
POST http://localhost:8080/api/hotels
```
Body:
```json
{
  "name": "Soyabean Residency",
  "address": "Seloo, Wardha",
  "city": "Wardha",
  "country": "India",
  "starRating": 5,
  "description": "Luxury hotel with great service"
}
```
📌 **Save the returned `id`** — this is your `hotelId`.

### Get All Hotels
```
GET http://localhost:8080/api/hotels
```

### Get Hotel by ID
```
GET http://localhost:8080/api/hotels/{id}
```

### Update Hotel
```
PUT http://localhost:8080/api/hotels/{id}
```

### Delete Hotel (soft delete)
```
DELETE http://localhost:8080/api/hotels/{id}
```

### Search by City
```
GET http://localhost:8080/api/hotels/search?city=Wardha
```

### Get Rooms for a Hotel
```
GET http://localhost:8080/api/hotels/{hotelId}/rooms
```

---

## 3️⃣ Inventory Service

### Create Inventory for a Room
```
POST http://localhost:8080/api/inventory
```
Body:
```json
{
  "hotelId": 3,
  "roomId": 101,
  "totalUnits": 10
}
```

### Get Inventory by Room
```
GET http://localhost:8080/api/inventory/room/{roomId}
```

### Get Inventory by Hotel
```
GET http://localhost:8080/api/inventory/hotel/{hotelId}
```

### Reserve Rooms (when a booking is made)
```
PUT http://localhost:8080/api/inventory/reserve
```
Body:
```json
{
  "roomId": 101,
  "quantity": 1
}
```

### Release Rooms (when a booking is cancelled)
```
PUT http://localhost:8080/api/inventory/release
```
Body: same shape as reserve.

### Check Availability
```
GET http://localhost:8080/api/inventory/check/{roomId}?quantity=1
```

---

## 4️⃣ Booking Service

### Create Booking
```
POST http://localhost:8080/api/bookings
```
Body:
```json
{
  "userId": 1,
  "roomId": 101,
  "hotelId": 3,
  "checkIn": "2026-07-10",
  "checkOut": "2026-07-15",
  "totalPrice": 7500.00
}
```
📌 **Save the returned `id`** — this is your `bookingId`.

### Get Booking by ID
```
GET http://localhost:8080/api/bookings/{id}
```

### Get Bookings by User
```
GET http://localhost:8080/api/bookings/user/{userId}
```

### Cancel Booking
```
DELETE http://localhost:8080/api/bookings/{id}
```

### Get All Bookings
```
GET http://localhost:8080/api/bookings
```

---

## 5️⃣ Payment Service

### Process Payment
```
POST http://localhost:8080/api/payments/process
```
Body:
```json
{
  "bookingId": 2,
  "userId": 1,
  "amount": 7500.00,
  "paymentMethod": "CREDIT_CARD"
}
```

### Refund Payment
```
POST http://localhost:8080/api/payments/refund/{id}
```

### Get Payment by ID
```
GET http://localhost:8080/api/payments/{id}
```

### Get Payment by Booking
```
GET http://localhost:8080/api/payments/booking/{bookingId}
```

### Get Payments by User
```
GET http://localhost:8080/api/payments/user/{userId}
```

---

## 6️⃣ Notification Service

### Send Notification
```
POST http://localhost:8080/api/notifications/send
```
Body:
```json
{
  "userId": 1,
  "bookingId": 2,
  "notificationType": "EMAIL",
  "recipient": "swayam@example.com",
  "subject": "Booking Confirmed",
  "message": "Your booking has been confirmed!"
}
```
> Notifications are logged to the `notification-service` console (no real email/SMS is sent — this is a placeholder for a real provider integration).

### Get Notifications by User
```
GET http://localhost:8080/api/notifications/user/{userId}
```

### Get Notifications by Booking
```
GET http://localhost:8080/api/notifications/booking/{bookingId}
```

### Get All Notifications
```
GET http://localhost:8080/api/notifications
```

---

## 🔄 Full Walkthrough (in order)

| Step | Request | What to save |
|---|---|---|
| 1 | `POST /api/users/register` (or `/login`) | `token` |
| 2 | `POST /api/hotels` | `hotelId` |
| 3 | `POST /api/inventory` | `roomId` (you choose this) |
| 4 | `GET /api/inventory/room/{roomId}` | confirm `availableUnits` |
| 5 | `POST /api/bookings` | `bookingId` |
| 6 | `PUT /api/inventory/reserve` | confirm `availableUnits` decreased |
| 7 | `POST /api/payments/process` | `transactionId` |
| 8 | `POST /api/notifications/send` | confirm `status: SENT` |
| 9 | `GET /api/bookings/{id}`, `/api/payments/booking/{id}`, `/api/notifications/user/{id}`, `/api/inventory/room/{roomId}` | final consistency check |

This is exactly the flow that was tested end-to-end and confirmed working for this project.

---

## ⚠️ Common Errors & Fixes

| Error | What it means | What to do |
|---|---|---|
| `401 Unauthorized` | Missing or invalid `Authorization` header | Add `Authorization: Bearer <token>` in Headers tab |
| `405 Method Not Allowed` | Wrong HTTP method selected | Double-check the method (GET/POST/PUT/DELETE) against this guide |
| `503 Service Unavailable` | Target microservice isn't registered with Eureka (crashed or not started) | Check `http://localhost:8761`, restart the missing service |
| `500 Internal Server Error` on register | Email already exists | Use a different email, or log in instead |
| Connection refused | API Gateway or the relevant service isn't running | Start the missing service, confirm with `netstat -ano | findstr :<port>` |

---

*For setup instructions and architecture details, see `README.md`.*
