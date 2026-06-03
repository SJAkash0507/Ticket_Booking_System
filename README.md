# 🎟️ Ticket Booking System

A Java-based desktop application for booking tickets, built with **Java Swing** for the graphical user interface. The project follows a layered architecture separating UI, business logic (modules), and data access (DAO), making it modular and maintainable.

---

## 📁 Project Structure

```
Ticket_Booking_System/
├── Main.java            
├── dao/                 
├── module/              
└── ui/                  
```

---

## ✨ Features

- **Authentication Screen** — Users are greeted with a login/register screen on launch
- **Ticket Booking** — Browse and book tickets through an interactive GUI
- **Layered Architecture** — Clean separation between UI, business logic, and data access layers
- **DAO Pattern** — Decoupled data access for easy swapping of storage backends
- **Thread-safe UI** — All Swing components are launched on the Event Dispatch Thread (EDT)

---

## 🛠️ Tech Stack

| Technology | Usage |
|---|---|
| Java | Core programming language |
| Java Swing | GUI framework |
| DAO Pattern | Data access layer |
| OOP Principles | Encapsulation, inheritance, polymorphism |

---

## 🚀 Getting Started

### Prerequisites

- **Java JDK 8** or higher installed
- An IDE such as **IntelliJ IDEA**, **Eclipse**

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/SJAkash0507/Ticket_Booking_System.git
   cd Ticket_Booking_System
   ```

2. **Open in your IDE**
   - Import the project as a Java project
   - Make sure the source root is set correctly so the `com.ticket` package is resolved

3. **Run the application**
   - Locate `Main.java` and run it
   - The application will launch the **AuthScreen** (login/register window)

### Compiling from the command line

```bash
# From the project root
javac -d out $(find . -name "*.java")
java -cp out com.ticket.Main
```

---

## 📐 Architecture

The project follows a three-layer architecture:

```
┌─────────────────────┐
│      UI Layer       │  ← Java Swing screens (AuthScreen, etc.)
├─────────────────────┤
│   Module / Logic    │  ← Business rules, domain models
├─────────────────────┤
│     DAO Layer       │  ← Data access, persistence
└─────────────────────┘
```
