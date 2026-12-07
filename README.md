# Bus Travel Booking Management System

**Spring Boot REST API, Interactive Visual Seat Selection & TiDB Cloud Integration**

A full-stack web-based Bus Travel Booking Management System developed using **Java, Spring Boot, Spring Data JPA, TiDB Cloud (MySQL-Compatible), HTML5, CSS3, Bootstrap 5**, and **JavaScript**. The application streamlines bus reservation management with an interactive 50-seat visual bus layout, real-time KPIs, printable boarding tickets, and multi-criteria booking reports.

> **Live Application (Render):** https://bustravelbooking.onrender.com  
> **GitHub Repository:** https://github.com/RakshithaSShetty07/BusTravelBooking  
> **Deployment Note:** Hosted on Render's free tier; the initial request may take approximately 50 seconds to wake the server after inactivity.

---

## 1. Key Features

- **Live KPI Dashboard:** Displays real-time totals for **Total Bookings**, **Total Ticket Fare (₹)**, **Today's Departures**, and **Available Buses**.
- **Interactive Visual Seat Selector (1–50):** Clickable bus chassis seat map showing **Available**, **Selected**, and **Booked** seats per bus and travel date to prevent double-booking.
- **Quick Bus Route Chips:** One-click bus selection automatically populates `BusNumber`, `Source`, `Destination`, and `TicketFare`.
- **Complete CRUD Operations:** Create reservations with automatic sequential `BookingID` generation, view records in a structured table, update existing bookings, and cancel single or multiple selected records.
- **Printable Bus Ticket:** Generates a formatted boarding pass modal with route details and barcode ready for printing.
- **Multi-Criteria Booking Reports:** Filter reservations by **Route** (Source to Destination), **Travel Date**, or **Passenger Name**.
- **Client & Server Validation:** Enforces required fields, prevents identical source and destination, restricts travel dates to today or future dates, and validates seat numbers (1–50) and positive ticket fares.

---

## 2. Technologies Used

| Layer | Technologies & Tools |
| :--- | :--- |
| **Backend** | Java 17+, Spring Boot, Spring Web (REST API), Spring Data JPA, Hibernate |
| **Frontend** | HTML5, CSS3, Bootstrap 5.3, Vanilla JavaScript (Fetch API) |
| **Database** | TiDB Cloud (MySQL-Compatible) / Local MySQL |
| **Build & Deployment** | Maven, Docker, Render Cloud Hosting, GitHub |

---
## 3. Project Structure

The project follows a layered architecture in Spring Boot, where each package handles a specific responsibility.

## 3. Project Structure

```text
BusTravelBookingManagementSystem/
│
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/busbooking/
│       │       ├── BusBookingApplication.java
│       │       │
│       │       ├── controller/
│       │       │   └── BusBookingController.java
│       │       │
│       │       ├── dto/
│       │       │   └── BusBookingDTO.java
│       │       │
│       │       ├── entity/
│       │       │   └── BusBooking.java
│       │       │
│       │       ├── exception/
│       │       │   ├── GlobalExceptionHandler.java
│       │       │   └── ResourceNotFoundException.java
│       │       │
│       │       ├── repository/
│       │       │   └── BusRepository.java
│       │       │
│       │       └── service/
│       │           ├── BusBookingService.java
│       │           └── BusBookingServiceImpl.java
│       │
│       └── resources/
│
├── target/
├── Dockerfile
├── pom.xml
└── README.md
```

---

## 4. Booking Entity Details

Each booking record stored in the `bus_bookings` table manages the following attributes:

| Field Name | Java Type | Description |
| :--- | :--- | :--- |
| `bookingId` | `Long` | Auto-generated sequential primary key (`1, 2, 3...`) |
| `passengerName` | `String` | Full name of the passenger (maximum 100 characters) |
| `busNumber` | `String` | Bus registration code (e.g., `KA-19-AB-1234`) |
| `source` | `String` | Departure city or stop location |
| `destination` | `String` | Arrival city or stop location |
| `travelDate` | `LocalDate` | Scheduled date of journey (`YYYY-MM-DD`) |
| `seatNumber` | `Integer` | Selected seat number (`1–50`) |
| `ticketFare` | `Double` | Ticket price in Indian Rupees (`₹`) |

---

## 5. REST API Endpoints

**Base URL:** `/api/v1/bus-bookings`

| Operation | Method | Endpoint | Description |
| :--- | :--- | :--- | :--- |
| **Add Booking** | `POST` | `/api/v1/bus-bookings` | Create a new bus reservation |
| **Get All Bookings** | `GET` | `/api/v1/bus-bookings` | Retrieve all booking records |
| **Get Booking by ID** | `GET` | `/api/v1/bus-bookings/{id}` | Retrieve a single booking by `bookingId` |
| **Update Booking** | `PUT` | `/api/v1/bus-bookings/{id}` | Update an existing reservation |
| **Delete Booking** | `DELETE` | `/api/v1/bus-bookings/{id}` | Cancel a booking by `bookingId` |
| **Route Report** | `GET` | `/api/v1/bus-bookings/reports/route?source=&dest=` | Filter bookings by source and destination |
| **Travel Date Report** | `GET` | `/api/v1/bus-bookings/reports/date?travelDate=` | Filter bookings by scheduled travel date |
| **Passenger Report** | `GET` | `/api/v1/bus-bookings/reports/passenger?passengerName=` | Search bookings by passenger name |
| **Available Buses** | `GET` | `/api/v1/buses` | Fetch pre-configured buses and route fares |

---

## 6. Database & Environment Setup

The application connects to a MySQL-compatible cloud database (**TiDB Cloud** in production or **local MySQL** during development). Sensitive database credentials are injected via environment variables rather than hardcoded in source files:

```properties
spring.datasource.url=${SPRING_DATASOURCE_URL}
spring.datasource.username=${SPRING_DATASOURCE_USERNAME}
spring.datasource.password=${SPRING_DATASOURCE_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
server.port=${PORT:8080}
```

In TiDB Cloud (`test` database), `AUTO_ID_CACHE = 1` is enabled on the `bus_bookings` table so that `bookingid` increments sequentially without distributed batch jumps across server restarts.

---

## 7. How to Run Locally

1. **Clone the Repository:**
   ```bash
   git clone https://github.com/RakshithaSShetty07/BusTravelBooking.git
   ```
   Open the project directory.

2. **Configure Database Variables:**  
   Set `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, and `SPRING_DATASOURCE_PASSWORD` in your environment or local `src/main/resources/application.properties`.

3. **Import & Run:**  
   Import as an *Existing Maven Project* in Eclipse/IntelliJ and run the main Spring Boot Application class, or execute:
   ```bash
   ./mvnw spring-boot:run
   ```

4. **Open in Browser:**  
   Visit `http://localhost:8080` to access the dashboard.

---

## 8. Application Screenshots

### Figure 1: Bus Travel Dashboard — Live KPIs, Manage Bookings Table, and Report Controls
<img width="1907" height="917" alt="Dashboard" src="https://github.com/user-attachments/assets/30381a93-9a73-4ecf-aa57-0cbbe7c95258" />


### Figure 2: Add New Booking — Quick Bus Route Chips, 50-Seat Visual Map, and Booking Form
<img width="1911" height="920" alt="Add1" src="https://github.com/user-attachments/assets/f2b10908-c7b6-4e4e-81ab-eac4ef75098d" />


### Figure 3: Booking Saved Confirmation — Sequential BookingID 5 Added with Updated KPIs
<img width="1917" height="917" alt="Add2" src="https://github.com/user-attachments/assets/6de7b7ee-d47a-48f3-af7f-1449e03fad0c" />


### Figure 4: Edit / Update Existing Booking — Updating Seat Selection for Booking ID 5
<img width="1917" height="902" alt="update1" src="https://github.com/user-attachments/assets/b2cdc810-a4a3-4373-ba48-20efbbd9f0a4" /> 
<img width="1907" height="951" alt="update2" src="https://github.com/user-attachments/assets/6a2709ea-5f5a-4fcc-8857-d83e2185e567" />


### Figure 5: Delete Booking Confirmation — Prompt Before Cancelling Booking #5
<img width="1897" height="907" alt="delete1" src="https://github.com/user-attachments/assets/3fe12b02-463b-445e-825f-bf566b130c75" />


### Figure 6: Booking Deleted State — Record Removed and Dashboard KPIs Recalculated
<img width="1910" height="882" alt="delete2" src="https://github.com/user-attachments/assets/bbc0bb1e-8cdd-4b23-85d5-26a8b352a1cd" />


### Figure 7: Report 1 — Search Bookings by Route (Karkala to Hebri)
<img width="1906" height="887" alt="searchbyroute" src="https://github.com/user-attachments/assets/3f603b9a-3ac7-419c-9265-1ccdab391648" />


### Figure 8: Report 2 — Search Bookings by Travel Date (2026-12-06)
<img width="1917" height="877" alt="searchbydate" src="https://github.com/user-attachments/assets/35f675ea-d995-451a-b90e-59528f5cfade" />


### Figure 9: Report 3 — Search Bookings by Passenger Name
<img width="1917" height="882" alt="searchbypassangername" src="https://github.com/user-attachments/assets/0a6a4ee6-6f17-45bd-ad24-95793c0aba0b" />


---

## 9. Project Evaluation Checklist

1. Open the dashboard and verify live KPI counters (**Total Bookings**, **Total TicketFare**, **Today's Departures**, and **Available Buses**).
2. Click **+ Add New Booking**, select a bus route chip and an available seat box, save the reservation, and verify sequential `BookingID` generation.
3. Click **Ticket** on any booking row to preview and print the boarding ticket.
4. Click **Edit** to modify seat assignment or passenger details and confirm the update.
5. Test **Route Report**, **Travel Date Report**, and **Passenger Report**, then restore the full table using **Show All**.
6. Delete a test booking record using **Delete** or **Delete Selected**.

---

## 10. Author Details

| | |
| :--- | :--- |
| **Author Name** | Rakshitha |
| **USN / Roll Number** | 4AL24CS157 |
| **GitHub Profile** | https://github.com/RakshithaSShetty07 |
| **Live Deployment** | https://bustravelbooking.onrender.com |
