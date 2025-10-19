# 🎬 Movie Booking Application Backend

This is the **backend** of the **Online Movie Booking System**, built using **Spring Boot**, **JWT Authentication**, and **PostgreSQL**.  
It powers the frontend with secure REST APIs for user management, bookings, movie and show operations, and Stripe payment integration.

---

## 🚀 Features

### 🔐 Authentication & Authorization

- Secure login and registration using **JWT**.
- Role-based access control (Admin / User).
- Password encryption using **Spring Security**.

### 🧑‍💼 Admin Features

- Manage Movies, Theaters, and Shows (Create, Update, Delete).
- View all users and bookings.
- Manage seat availability and pricing.

### 🎟️ User Features

- View and book available movies and showtimes.
- Select and reserve seats in real-time.
- View booking history.
- Make secure payments via **Stripe** integration.

---

## 🏗 Tech Stack

- **Java 23**
- **Spring Boot 3+**
- **Spring Security + JWT**
- **PostgreSQL** (Database)
- **Stripe Payment API**
- **Render** (for backend hosting)
- **Maven** (build tool)

---

## 🧠 API Modules

| Module             | Description                                        |
| ------------------ | -------------------------------------------------- |
| **Auth Module**    | Handles registration, login, and token validation. |
| **Movie Module**   | Manage movie details and posters.                  |
| **Theater Module** | Manage theaters and screens.                       |
| **Show Module**    | Schedule and manage movie showtimes.               |
| **Booking Module** | Handle seat selection and booking.                 |
| **Payment Module** | Integrate with Stripe for online payments.         |

---

## 🌍 Hosting on Render

1. Push your backend code to GitHub.
2. Go to [Render](https://render.com/).
3. Create a new **Web Service** and connect your GitHub repository.
4. Add the environment variables (database, JWT secret, Stripe keys).
5. Set the build command:
   ```bash
   ./mvnw clean package
   ```
6. Set the start command:
   ```bash
   java -jar target/movie-booking-backend-0.0.1-SNAPSHOT.jar
   ```

---

## 🎥 Walkthrough Video

🔗 **Project Walkthrough (Google Drive)** – https://drive.google.com/file/d/1r31mDVp2kH7dOpMYN_6007pXkH2v3o58/view?usp=sharing
