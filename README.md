# Spring Boot JWT Authentication

A robust and secure user authentication system built with **Spring Boot** and **Spring Security**. This project implements **JSON Web Tokens (JWT)** to handle stateless authentication, allowing users to register, log in, and access protected resources securely.

## 🚀 Overview

This application serves as a backend security module. It moves beyond basic Basic Auth by implementing a standardized JWT flow:
1.  Users exchange credentials (username/password) for a secure **Token**.
2.  This Token is attached to subsequent requests to access private endpoints.
3.  The system validates the Token without needing to query the database for every single request (stateless).

## 🛠️ Tech Stack

* **Language:** Java
* **Framework:** Spring Boot 3+
* **Security:** Spring Security 6
* **Token Standard:** JWT (JSON Web Tokens) using `jjwt` library
* **Database:** (Add your DB here, e.g., PostgreSQL / MySQL / H2)

## 📂 Project Structure

The core security logic is divided into these key components:

* **`UserController`**: The entry point for Registration and Login endpoints.
* **`JwtFilter`**: A custom filter that intercepts every request to validate the JWT before it reaches the controller.
* **`JwtService`**: The utility class responsible for generating, signing, and decoding JWTs.
* **`MyUserDetailsService`**: Bridges the gap between the database and Spring Security by loading user data.
* **`UserPrincipal`**: A wrapper class that adapts the database `User` entity to the Spring Security `UserDetails` interface.

## ⚙️ How It Works (The Flow)

1.  **Registration:** The user sends a `POST` request with user details. The system saves the user to the database.
2.  **Login:** The user sends a `POST` request with credentials.
    * The `AuthenticationManager` verifies the password.
    * If valid, `JwtService` generates a signed JWT string.
3.  **Accessing Protected Routes:**
    * The client sends the JWT in the `Authorization` header (`Bearer <token>`).
    * `JwtFilter` intercepts the request, extracts the token, and validates the signature.
    * If valid, the user is authenticated in the `SecurityContext` and granted access.

## 🔌 API Endpoints

### 1. Register a User
* **URL:** `/register`
* **Method:** `POST`
* **Body:**
    ```json
    {
        "username": "johndoe",
        "password": "securepassword123"
    }
    ```

### 2. Login
* **URL:** `/login`
* **Method:** `POST`
* **Body:**
    ```json
    {
        "username": "johndoe",
        "password": "securepassword123"
    }
    ```
* **Response:** Returns a JWT String (e.g., `eyJhbGciOiJIUzI1...`)

### 3. Access Protected Data
* **URL:** `/` (or any other protected endpoint)
* **Method:** `GET` / `POST`
* **Header:**
    * Key: `Authorization`
    * Value: `Bearer <your_jwt_token_here>`
## 🛡️ Security Details

* **Encryption:** Passwords should be hashed using `BCryptPasswordEncoder` (ensure this is configured in your SecurityConfig).
* **Secret Key:** The JWT signature uses a generic secret key (Note: In production, store this key in environment variables, not hardcoded in Java).
* **Token Expiry:** Tokens are set to expire after 3 minutes to enhance security.
