# Cafe Manager - Java Desktop Application

A full-featured Java desktop application for managing a cafe's food menu, built with JavaFX and Hibernate.

## Features

- **User Authentication & Authorization**
  - User registration and login
  - Password hashing with BCrypt
  - Role-based access control (ADMIN and USER)

- **Food Management (CRUD)**
  - Create, read, update, and delete food items
  - Admin-only food management
  - User-friendly food browsing

- **Modern JavaFX UI**
  - Login and registration screens
  - Main menu with food cards
  - Food detail view
  - Admin panel with table view

## Technology Stack

- **Java 17**
- **JavaFX 21** - Desktop UI framework
- **Hibernate 6.4.4** - ORM framework
- **PostgreSQL** - Database
- **BCrypt** - Password hashing
- **Maven** - Build tool

## Project Structure

```
cafe-manager/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/cafe/
│   │   │       ├── CafeManagerApplication.java  # Main application entry point
│   │   │       ├── config/
│   │   │       │   └── HibernateUtil.java       # Hibernate configuration
│   │   │       ├── model/
│   │   │       │   ├── User.java                # User entity
│   │   │       │   ├── Role.java                # Role enum
│   │   │       │   └── Food.java                # Food entity
│   │   │       ├── repository/
│   │   │       │   ├── UserRepository.java      # User data access
│   │   │       │   └── FoodRepository.java      # Food data access
│   │   │       ├── service/
│   │   │       │   ├── UserService.java         # User business logic
│   │   │       │   ├── FoodService.java         # Food business logic
│   │   │       │   └── AuthService.java         # Authentication service
│   │   │       └── controller/
│   │   │           ├── LoginController.java      # Login screen controller
│   │   │           ├── RegisterController.java  # Register screen controller
│   │   │           ├── MainMenuController.java  # Main menu controller
│   │   │           ├── FoodDetailController.java # Food detail controller
│   │   │           └── AdminPanelController.java # Admin panel controller
│   │   └── resources/
│   │       ├── application.properties           # Database configuration
│   │       ├── schema.sql                       # Database schema
│   │       ├── sample-data.sql                  # Sample data
│   │       └── com/cafe/ui/
│   │           ├── login.fxml                   # Login screen
│   │           ├── register.fxml                # Register screen
│   │           ├── main-menu.fxml               # Main menu screen
│   │           ├── food-detail.fxml             # Food detail screen
│   │           └── admin-panel.fxml             # Admin panel screen
│   └── test/
└── pom.xml                                       # Maven configuration
```

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL (or Docker to run PostgreSQL)
- Docker (optional, for running PostgreSQL in a container)

## Setup Instructions

### 1. Database Setup

#### Option A: Using Docker (Recommended)

**Windows:**
```batch
docker-postgresql.bat
```

**Linux/Mac:**
```bash
chmod +x docker-postgresql.sh
./docker-postgresql.sh
```

#### Option B: Manual PostgreSQL Setup

1. Install PostgreSQL
2. Create a database named `cafe_db`
3. Update `src/main/resources/application.properties` with your database credentials

### 2. Database Configuration

Edit `src/main/resources/application.properties`:

```properties
db.url=jdbc:postgresql://localhost:5432/cafe_db
db.username=postgres
db.password=postgres
```

### 3. Build and Run

```bash
# Build the project
mvn clean compile

# Run the application
mvn javafx:run
```

Or run from your IDE:
- Main class: `com.cafe.CafeManagerApplication`

## Default Login Credentials

**Admin Account:**
- Email: `admin@cafe.com`
- Password: `password123`

**User Account:**
- Email: `john@example.com`
- Password: `password123`

## Database Schema

### Users Table
- `id` (BIGSERIAL PRIMARY KEY)
- `name` (VARCHAR(255))
- `email` (VARCHAR(255) UNIQUE)
- `password` (VARCHAR(255)) - BCrypt hashed
- `role` (VARCHAR(20)) - ADMIN or USER

### Foods Table
- `id` (BIGSERIAL PRIMARY KEY)
- `name` (VARCHAR(255))
- `description` (TEXT)
- `price` (DOUBLE PRECISION)
- `category` (VARCHAR(100))
- `image_url` (VARCHAR(500))

## Features by Role

### ADMIN
- Create, update, and delete food items
- Access admin panel
- View all food items in a table

### USER
- View food list
- View food details
- Cannot modify food items

## Architecture

The application follows the **MVC (Model-View-Controller)** pattern:

- **Model**: Entity classes (User, Food)
- **View**: FXML files for UI
- **Controller**: JavaFX controllers handling user interactions
- **Repository**: Data access layer using Hibernate
- **Service**: Business logic layer

## Troubleshooting

### Database Connection Issues
- Ensure PostgreSQL is running
- Check database credentials in `application.properties`
- Verify database `cafe_db` exists

### JavaFX Runtime Issues
- Ensure JavaFX dependencies are properly loaded
- Check Java version (requires Java 17+)

### Hibernate Issues
- Check Hibernate configuration in `HibernateUtil.java`
- Verify entity annotations are correct
- Check database schema matches entity definitions

## License

This project is created for educational purposes.
