# 🎓 Student Management System

## 📌 Overview

The Student Management System is a lightweight, full-stack web application built completely from scratch without using heavy frameworks. It is designed to manage student records efficiently while keeping the architecture simple, fast, and independent.

The system allows users to add, view, update, and delete student data through a clean web interface, with a Java-based backend handling all operations.

---

## 🚀 Features

* Add new student records
* View all students in real-time
* Update student details
* Delete student records
* Fast and lightweight performance

---

## 🛠️ Technology Stack

### 🔹 Backend Architecture

* **Core Java (Java SE):** Used pure Java objects (POJOs) to represent and manage student data.
* **Java Built-in HttpServer:** Implemented using `com.sun.net.httpserver.HttpServer` instead of frameworks like Spring Boot or Tomcat. It handles HTTP requests, serves frontend files, and works as a REST API.
* **SQLite Database:** A lightweight, serverless database storing all data in a local `database.db` file.
* **JDBC (sqlite-jdbc.jar):** Used Java Database Connectivity API to connect Java code with SQLite and execute SQL queries.

### 🔹 Frontend Web UI

* **Vanilla HTML5:** Structured the UI using semantic elements like `<main>`, `<aside>`, and `<nav>`.
* **Vanilla CSS3:** Styled using pure CSS with:

  * CSS Grid & Flexbox for layout
  * CSS Variables for theming (dark mode)
  * Custom animations and glassmorphism effects
* **Google Fonts:** Used the 'Inter' font for modern typography.
* **Vanilla JavaScript (ES6+):**

  * Handles all frontend logic in `app.js`
  * Uses Fetch API to communicate with backend
  * Performs operations without page reload (asynchronous calls)

---

## 📂 Project Structure

```
SMS/
│
├── src/                # Java source files
├── public/             # Frontend (HTML, CSS, JS)
├── lib/                # External JAR libraries
├── database.db         # SQLite database file
└── README.md           # Project documentation
```

---

## ⚙️ How to Run the Project

1. Clone the repository:

```
git clone https://github.com/akash-kangune/Student-Management-System.git
```

2. Open the project in any Java IDE (IntelliJ / Eclipse)

3. Add all JAR files from the `lib` folder to your project build path

4. Run the `Server.java` file

5. Open your browser and go to:

```
http://localhost:8080
```

---

## 💡 Key Learning Outcomes

* Built a backend without using frameworks
* Understood how HTTP servers work internally in Java
* Implemented REST-like APIs using core Java
* Connected Java with a database using JDBC
* Created a fully functional frontend without frameworks

---

## 🔮 Future Improvements

* Add user authentication (Login/Signup)
* Replace SQLite with MySQL/PostgreSQL
* Improve UI/UX design
* Deploy application online (cloud hosting)

---

## 👨‍💻 Author

**Akash Kangune**
GitHub: [https://github.com/akash-kangune](https://github.com/akash-kangune)

---

## ⭐ Note

This project focuses on strong fundamentals by avoiding heavy frameworks and building everything from scratch
