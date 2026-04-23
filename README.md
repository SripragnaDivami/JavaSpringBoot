# User Expense Tracker

A RESTful API built with Spring Boot for managing users, their expense records, and expense categories. Each user has a profile and can create expenses tagged with one or more categories.

---


## Project Structure

```
src/main/java/com/divami/userexpensetracker/
│
├── UserExpenseTrackerApplication.java
│
├── controller/
│   ├── UserController.java               # /api/user
│   ├── UserProfileController.java        # /api/user-profile
│   ├── CategoryController.java           # /api/category
│   └── ExpenseController.java            # /api/expense
│
├── service/
│   ├── BaseService.java                  # Shared logger for all services
│   ├── UserService.java
│   ├── UserProfileService.java
│   ├── CategoryService.java
│   ├── ExpenseService.java
│   └── impl/
│       ├── UserServiceImpl.java
│       ├── UserProfileServiceImpl.java
│       ├── CategoryServiceImpl.java
│       └── ExpenseServiceImpl.java
│
├── repository/
│   ├── UserRepository.java
│   ├── UserProfileRepository.java
│   ├── CategoryRepository.java
│   └── ExpenseRepository.java
│
├── entity/
│   ├── User.java
│   ├── UserProfile.java
│   ├── Category.java
│   └── Expense.java
│
├── dto/
│   ├── UserDTO.java
│   ├── UserProfileDTO.java
│   ├── CategoryDTO.java
│   └── ExpenseDTO.java
│
└── exception/
    ├── ResourceNotFoundException.java
    └── GlobalExceptionHandler.java
```

---

## Database Schema

### Tables (auto-created by Hibernate)

| Table | Description |
|---|---|
| `users` | Registered users |
| `user_profile` | One-to-one profile details per user |
| `category` | Expense categories |
| `expense` | Expense records belonging to a user |
| `expense_category` | Join table — many-to-many between expense and category |

### Entity Relationships

```
User      (1) ── (1)  UserProfile
User      (1) ── (N)  Expense
Expense   (N) ── (N)  Category    via expense_category
```

---


## Running the Application

```bash
mvn spring-boot:run
```

- Application runs on: `http://localhost:8080`
- Swagger UI: `http://localhost:8080/swagger-ui.html`

---

## API Endpoints

### User — `/api/user`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/user/createUser` | Create a new user |
| GET | `/api/user/all` | Get all users |
| GET | `/api/user/{id}` | Get user by ID |
| PUT | `/api/user/{id}` | Update user by ID |
| DELETE | `/api/user/{id}` | Delete user by ID |

**POST / PUT Request Body:**

---

### User Profile — `/api/user-profile`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/user-profile` | Create a profile for a user |
| GET | `/api/user-profile` | Get all profiles |
| GET | `/api/user-profile/{id}` | Get profile by profile ID |
| GET | `/api/user-profile/user/{userId}` | Get profile by user ID |
| PUT | `/api/user-profile/{id}` | Update profile by ID |
| DELETE | `/api/user-profile/{id}` | Delete profile by ID |

**POST / PUT Request Body:**

---

### Category — `/api/category`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/category/createcategory` | Create a new category |
| GET | `/api/category/all` | Get all categories |
| GET | `/api/category/{id}` | Get category by ID |
| PUT | `/api/category/{id}` | Update category by ID |
| DELETE | `/api/category/{id}` | Delete category by ID |

**POST / PUT Request Body:**


---

### Expense — `/api/expense`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/expense/createExpense` | Create a new expense |
| GET | `/api/expense/all` | Get all expenses |
| GET | `/api/expense/{id}` | Get expense by ID |
| PUT | `/api/expense/{id}` | Update expense by ID |
| DELETE | `/api/expense/{id}` | Delete expense by ID |
| GET | `/api/expense/user/{userId}` | Get all expenses for a user |
| GET | `/api/expense/category/{categoryId}` | Get all expenses for a category |

**POST / PUT Request Body:**

---

## Exception Handling

All exceptions are handled centrally in `GlobalExceptionHandler` using `@ControllerAdvice`. Controllers have no try-catch blocks — exceptions thrown in the service layer are caught here automatically.


---

## DTO Design

Fields marked as **Read Only** are auto-generated or server-derived. They are excluded from POST/PUT request bodies in Swagger but included in all GET responses.


## Logging

All service implementations extend `BaseService`, which provides a shared SLF4J logger using `LoggerFactory.getLogger(getClass())`. This ensures each class logs under its own name without repeating the logger declaration everywhere.


