# Bus Travel Booking Management System

A complete Spring Boot + MySQL + Bootstrap project for the Project 8 specification.

## Requirements
- Java 17 or later
- Maven (or use Eclipse/STS Maven support)
- MySQL Server
- Internet connection for Bootstrap CDN on the frontend

## 1. Create the database
Run this in MySQL Workbench:

```sql
CREATE DATABASE bus_booking_db;
```

The application also has `createDatabaseIfNotExist=true`, so the database can be created automatically if the MySQL user has permission.

## 2. Configure MySQL password
Open `src/main/resources/application.properties` and replace:

```properties
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

with your actual MySQL root password. Do not share your password.

## 3. Import into Eclipse
1. Extract the ZIP.
2. Open Eclipse.
3. Select **File > Import > Maven > Existing Maven Projects**.
4. Browse to the extracted `BusTravelBookingManagementSystem` folder.
5. Select `pom.xml`, then Finish.
6. Wait for Maven dependencies to download.
7. Open `BusBookingApplication.java`.
8. Right-click > **Run As > Spring Boot App** (or Java Application).

## 4. Open the frontend
When the application starts, open:

`http://localhost:8080/`

The frontend is served by Spring Boot from `src/main/resources/static`.

## 5. REST API endpoints

| Method | URL | Purpose |
|---|---|---|
| POST | `/api/v1/bus-bookings` | Create booking |
| GET | `/api/v1/bus-bookings` | Display all bookings |
| GET | `/api/v1/bus-bookings/{id}` | Get one booking |
| PUT | `/api/v1/bus-bookings/{id}` | Update booking |
| DELETE | `/api/v1/bus-bookings/{id}` | Cancel booking |
| GET | `/api/v1/bus-bookings/reports/route?source=Mangalore&dest=Udupi` | Route report |
| GET | `/api/v1/bus-bookings/reports/date?travelDate=2026-12-01` | Date report |
| GET | `/api/v1/bus-bookings/reports/passenger?passengerName=Anu` | Passenger report |

## 6. Sample JSON for POST
```json
{
  "passengerName": "Anu Shetty",
  "busNumber": "KA-19-1234",
  "source": "Mangalore",
  "destination": "Bengaluru",
  "travelDate": "2026-12-01",
  "seatNumber": 12,
  "ticketFare": 650.00
}
```

## Validation included
- Source and destination cannot be the same.
- Seat number must be between 1 and 50.
- Travel date must be today or a future date.
- Ticket fare must be greater than zero.
- A seat cannot be booked twice for the same bus and travel date.
- Duplicate-seat validation also applies when updating a booking.

## Database table
Hibernate creates the `BusBookings` table automatically using `spring.jpa.hibernate.ddl-auto=update`.
