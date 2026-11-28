# Starlight Stays & Resorts — Frontend

React + Vite frontend for the Spring Boot microservices project.

## Run
1. Start Eureka (`8761`), auth-service, room-service, booking-service and API Gateway (`8080`).
2. In this folder run:
   ```bash
   npm install
   npm run dev
   ```
3. Open the URL printed by Vite (usually http://localhost:5173).

## API integration
Uses API Gateway at `http://localhost:8080`:
- `POST /api/auth/register`
- `POST /api/auth/login` (stores returned JWT)
- `GET/POST/PUT/DELETE /api/rooms`
- `GET/POST /api/bookings` and `GET /api/bookings/:id`

If browser requests are blocked, enable CORS for `http://localhost:5173` in the Spring services / gateway.
The Manage rooms page currently uses the room CRUD APIs; secure it behind admin authorization in production.
