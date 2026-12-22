# Bodyweight Planner

**A Desktop-Based Fitness & Nutrition Management Application**

Bodyweight Planner is a Java Swing desktop application designed to help individuals and students manage their daily fitness routines, nutritional intake, meal planning, and workout schedules.

Built with **Java 21, PostgreSQL, and JDBC**, the application provides an integrated platform for tracking fitness goals, managing food budgets, organizing weekly workout routines, and generating comprehensive reports using relational database queries.

Users can define their fitness goals — **Bulking, Cutting, or Maintain** — calculate their daily calorie requirements, create meal plans from a local food catalog, manage workout schedules, and monitor their overall fitness progress through an integrated dashboard.

---

## Table of Contents

- [Overview](#overview)
- [Key Features](#key-features)
- [Screenshots](#screenshots)
- [Technology Stack](#technology-stack)
- [System Architecture](#system-architecture)
- [Object-Oriented Programming Implementation](#object-oriented-programming-implementation)
- [Database Design](#database-design)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Database Configuration](#database-configuration)
- [Build and Run](#build-and-run)
- [Running with IntelliJ IDEA](#running-with-intellij-idea)
- [Application Modules](#application-modules)
- [Development Guidelines](#development-guidelines)
- [Troubleshooting](#troubleshooting)
- [Team Members](#team-members)
- [Documentation](#documentation)
- [License](#license)

---

## Overview

Bodyweight Planner is developed as a desktop application that combines fitness management and nutrition planning into a single system.

The application focuses on three primary domains:

| Domain | Description |
|---|---|
| User Management | User profiles, fitness goals, and calorie requirements |
| Nutrition Management | Food catalogs, meal planning, nutritional tracking, and daily budgets |
| Workout Management | Exercise catalogs, weekly workout schedules, and activity tracking |

The application uses a layered architecture to separate user interface components, business logic, data access operations, and database connectivity.

This separation improves code organization, maintainability, and extensibility while demonstrating fundamental Object-Oriented Programming (OOP) concepts.

### Project Objectives

- Provide an accessible desktop-based fitness management solution.
- Help users estimate their daily calorie requirements using BMR and TDEE calculations.
- Support meal planning based on nutritional requirements and available budgets.
- Provide a structured local food catalog.
- Allow users to organize weekly workout schedules.
- Integrate nutritional and workout information into comprehensive reports.
- Demonstrate OOP principles, DAO patterns, JDBC connectivity, and relational database design.

---

## Key Features

### 1. User Profile Management

Manage personal information and fitness-related parameters.

- Create, read, update, and delete user profiles.
- Store body weight, height, age, and gender.
- Configure daily activity levels.
- Set daily food budget limits.
- Select fitness goals:
    - Bulking
    - Cutting
    - Maintain
- Calculate estimated daily calorie requirements.

### 2. BMR & TDEE Calculator

Estimate daily energy requirements using established metabolic calculation formulas.

**Basal Metabolic Rate (BMR)**

Estimates the energy required by the body at rest.

**Total Daily Energy Expenditure (TDEE)**

Estimates total daily calorie expenditure by incorporating the user's activity level.

The application uses these calculations as a basis for determining daily calorie targets.

### 3. Local Food Catalog

Manage a catalog of locally available food items.

- Add new food entries.
- Update food information.
- Remove food entries.
- Store estimated prices.
- Track calorie information.
- Store protein, carbohydrate, and fat content.
- Define serving units.

### 4. Meal Planning & Budget Management

Create daily meal plans based on nutritional requirements and available budgets.

- Create daily meal plans.
- Select foods from the catalog.
- Organize meals by eating time:
    - Breakfast
    - Lunch
    - Dinner
    - Snacks
- Configure serving quantities.
- Calculate estimated total calories.
- Calculate estimated total food expenses.
- Monitor daily budget utilization.

### 5. Workout Catalog

Manage a collection of bodyweight exercises and workout activities.

- Add, edit, and delete workout entries.
- Organize exercises by category.
- Define difficulty levels.
- Record required equipment.
- Store estimated calories burned.

### 6. Weekly Workout Scheduling

Organize workout activities into a structured weekly schedule.

- Assign exercises to specific days.
- Configure the number of sets.
- Configure repetitions.
- Define workout duration.
- Track workout completion status.

### 7. Integrated Dashboard

Provides a centralized overview of fitness and nutrition information.

Dashboard indicators include relevant user information, calorie targets, meal planning summaries, budget information, and workout activity.

### 8. SQL JOIN Reporting

Generate integrated reports by combining information from multiple relational database tables.

The reporting module demonstrates relational queries involving:

- Users
- Meal plans
- Meal plan items
- Foods
- Workouts
- Workout schedules

Reports support searching and filtering to help users access relevant information.

---

## Technology Stack

Bodyweight Planner uses a lightweight Java desktop technology stack with direct JDBC database connectivity.

### Core Technologies

| Technology | Version | Purpose |
|---|---|---|
| Java | JDK 21 | Primary programming language |
| Java Swing | JDK 21 | Desktop GUI framework |
| PostgreSQL | Compatible supported release | Relational database management system |
| JDBC | Java Database Connectivity | Database communication API |
| PostgreSQL JDBC Driver | 42.7.14 | PostgreSQL connectivity for Java |
| FlatLaf | 3.8 | Modern Swing Look and Feel |

### Infrastructure & Development Tools

| Technology | Purpose |
|---|---|
| Docker | Containerization for the database environment |
| Docker Compose | PostgreSQL service orchestration |
| PowerShell | Build and execution commands on Windows |
| IntelliJ IDEA | Java development environment |
| Git | Source code version control |
| GitHub | Repository hosting and collaboration |

### Libraries & Dependencies

#### FlatLaf 3.8

A modern, open-source Look and Feel library for Java Swing.

FlatLaf improves the visual appearance of traditional Swing components and provides support for consistent UI styling.

Used for:

- Application theme configuration.
- Modern component appearance.
- Consistent colors and typography.
- Light and dark UI themes.

Repository: https://www.formdev.com/flatlaf/

#### PostgreSQL JDBC Driver 42.7.14

The official PostgreSQL JDBC driver allows Java applications to communicate with PostgreSQL databases using the JDBC API.

Used for:

- Opening database connections.
- Executing SQL statements.
- Retrieving query results.
- Managing database operations.

Repository: https://github.com/pgjdbc/pgjdbc

### Why These Technologies?

**Java Swing**

Provides a native desktop application development approach without requiring a separate web server or browser-based interface.

**PostgreSQL**

Provides relational database capabilities, constraints, foreign keys, and SQL JOIN operations required for managing interconnected application data.

**JDBC**

Allows direct database access without introducing an ORM framework, making SQL operations and relational database interactions explicit.

**Docker Compose**

Simplifies local PostgreSQL deployment and makes the development database environment easier to reproduce.

**FlatLaf**

Modernizes the Java Swing interface while preserving the existing Swing component architecture.

---

## System Architecture

The application follows a layered architecture that separates presentation, business logic, database access, and connection management.

### Architecture Overview

```text
+---------------------------------------+
|              USER                     |
+---------------------------------------+
                  |
                  v
+---------------------------------------+
|            PRESENTATION               |
|                                       |
|             Java Swing                |
|                                       |
|  Dashboard | Users | Foods | Reports  |
|                                       |
+---------------------------------------+
                  |
                  v
+---------------------------------------+
|             SERVICE LAYER             |
|                                       |
|  UserService                          |
|  NutritionService                     |
|  WorkoutService                       |
|  ReportService                        |
|                                       |
|  Business Logic & Validation          |
+---------------------------------------+
                  |
                  v
+---------------------------------------+
|               DAO LAYER               |
|                                       |
|  UserDAO                              |
|  FoodDAO                              |
|  MealPlanDAO                          |
|  WorkoutDAO                           |
|  WorkoutScheduleDAO                   |
|                                       |
|  DAO Implementations                  |
+---------------------------------------+
                  |
                  v
+---------------------------------------+
|          DATABASE CONNECTION          |
|                                       |
|  DatabaseConnection                   |
|  KoneksiDB                            |
|                                       |
|  JDBC + PreparedStatement             |
+---------------------------------------+
                  |
                  v
+---------------------------------------+
|             DATABASE                  |
|                                       |
|              PostgreSQL               |
|                                       |
|  Users | Foods | Meal Plans            |
|  Meal Plan Items | Workouts            |
|  Workout Schedules                    |
+---------------------------------------+
```

### Architecture Layers

#### Presentation Layer

Responsible for application interaction and visual presentation.

Implemented using Java Swing.

Responsibilities:

- Display application pages.
- Receive user input.
- Display database records.
- Handle user interactions.
- Communicate with the Service Layer.

#### Service Layer

Responsible for business logic and application rules.

Main services:

| Service | Responsibility |
|---|---|
| UserService | User operations and BMR/TDEE calculations |
| NutritionService | Meal planning and budget calculations |
| WorkoutService | Workout and schedule management |
| ReportService | Integrated reporting and SQL JOIN operations |

#### DAO Layer

DAO stands for Data Access Object.

This layer separates database operations from business logic.

Each DAO interface defines the available data access operations, while its implementation provides the actual PostgreSQL queries using JDBC.

Main DAO interfaces:

- UserDAO
- FoodDAO
- MealPlanDAO
- WorkoutDAO
- WorkoutScheduleDAO

#### Database Connection Layer

Provides database connectivity and JDBC utilities.

Components:

- DatabaseConnection
- KoneksiDB

Database operations use JDBC and PreparedStatement with try-with-resources for resource management.

#### Database Layer

PostgreSQL stores application data using relational tables, primary keys, foreign keys, and database constraints.

---

## Object-Oriented Programming Implementation

The project incorporates fundamental OOP principles and design patterns as part of its implementation.

### 1. Encapsulation

All model attributes are encapsulated using private access modifiers.

Access to model attributes is provided through getter and setter methods, with validation where applicable.

Example:

```java
public class User {

    private String name;
    private double weight;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
```

### 2. Abstract Class & Inheritance

The project uses an abstract base entity to provide shared characteristics across application models.

**BaseEntity Hierarchy**

```text
                 BaseEntity
                  (abstract)
                      |
       +--------------+---------------+
       |              |               |
      User         MealPlan      MealPlanItem
       |
   (Other subclasses)
       |
   WorkoutSchedule
       |
   CatalogItem
    (abstract)
       |
       +------------------+
       |                  |
      Food             Workout
```

The intended inheritance relationships are:

- BaseEntity → User
- BaseEntity → MealPlan
- BaseEntity → MealPlanItem
- BaseEntity → WorkoutSchedule
- BaseEntity → CatalogItem
- CatalogItem → Food
- CatalogItem → Workout

`CatalogItem` provides shared catalog characteristics for food and workout entities.

### 3. Interface & Polymorphism

DAO operations are defined using interfaces.

Implementations provide database-specific behavior.

```text
UserDAO
   |
   +---- UserDAOImpl

FoodDAO
   |
   +---- FoodDAOImpl

MealPlanDAO
   |
   +---- MealPlanDAOImpl

WorkoutDAO
   |
   +---- WorkoutDAOImpl

WorkoutScheduleDAO
   |
   +---- WorkoutScheduleDAOImpl
```

Polymorphism is also demonstrated through overridden methods such as:

- `getRingkasan()`
- `getTipeKalori()`

Food and Workout provide different implementations of catalog-related behavior.

### 4. Abstraction

Abstract classes and interfaces hide implementation details while exposing the operations needed by other components.

For example, the Service Layer can interact with DAO interfaces without directly depending on the SQL implementation.

### 5. Singleton Pattern

`DatabaseConnection` implements the Singleton design pattern to provide a centralized database connection manager.

### 6. DAO Design Pattern

The DAO pattern separates persistence logic from the rest of the application.

This makes the application easier to maintain and allows database implementation details to remain isolated.

---

## Database Design

Bodyweight Planner uses PostgreSQL with six primary relational tables.

### Entity Relationship Overview

```text
                 +----------------+
                 |     users      |
                 +----------------+
                        |
            +-----------+-----------+
            |                       |
            v                       v
    +---------------+     +--------------------+
    |  meal_plans   |     | workout_schedules  |
    +---------------+     +--------------------+
            |                       |
            v                       v
    +------------------+     +-------------+
    | meal_plan_items  |     |  workouts   |
    +------------------+     +-------------+
            |
            v
       +---------+
       |  foods  |
       +---------+
```

### Database Tables

| Table | Description |
|---|---|
| users | User profiles, activity levels, budgets, and fitness goals |
| foods | Local food catalog and nutritional information |
| meal_plans | Daily meal plan headers |
| meal_plan_items | Individual food entries in meal plans |
| workouts | Exercise catalog |
| workout_schedules | User workout schedules and completion status |

### Relationships

| Relationship | Type |
|---|---|
| Users → Meal Plans | One-to-Many |
| Meal Plans → Meal Plan Items | One-to-Many |
| Foods → Meal Plan Items | One-to-Many |
| Users → Workout Schedules | One-to-Many |
| Workouts → Workout Schedules | One-to-Many |

### Database Features

- Primary Key constraints.
- Foreign Key constraints.
- Unique constraints.
- Referential integrity.
- Cascading and restrictive deletion rules where appropriate.
- Initial seed data for development and testing.

Database initialization is managed through:

```text
database/schema.sql
```

The schema includes DDL definitions and seed data, with at least five initial records per table.

For detailed database relationships, see:

[`_docs/diagrams/erd.md`](_docs/diagrams/erd.md)

---

## Project Structure

```text
pbo_project_uas/
│
├── _docs/
│   ├── PRD.md
│   ├── diagrams/
│   │   ├── erd.md
│   │   └── class-diagram.md
│   ├── tickets/
│   └── done/
│
├── database/
│   └── schema.sql
│
├── lib/
│   ├── flatlaf-3.8.jar
│   ├── postgresql-42.7.14.jar
│   └── README.md
│
├── src/
│   └── com/
│       └── bodyweightplanner/
│           │
│           ├── config/
│           │   └── DatabaseConnection.java
│           │
│           ├── dao/
│           │   ├── UserDAO.java
│           │   ├── FoodDAO.java
│           │   ├── MealPlanDAO.java
│           │   ├── WorkoutDAO.java
│           │   ├── WorkoutScheduleDAO.java
│           │   └── impl/
│           │       ├── UserDAOImpl.java
│           │       ├── FoodDAOImpl.java
│           │       ├── MealPlanDAOImpl.java
│           │       ├── WorkoutDAOImpl.java
│           │       └── WorkoutScheduleDAOImpl.java
│           │
│           ├── model/
│           │   ├── BaseEntity.java
│           │   ├── CatalogItem.java
│           │   ├── User.java
│           │   ├── Food.java
│           │   ├── MealPlan.java
│           │   ├── MealPlanItem.java
│           │   ├── Workout.java
│           │   └── WorkoutSchedule.java
│           │
│           ├── service/
│           │   ├── UserService.java
│           │   ├── NutritionService.java
│           │   ├── WorkoutService.java
│           │   └── ReportService.java
│           │
│           ├── ui/
│           │   ├── MainApp.java
│           │   ├── theme/
│           │   │   └── AppTheme.java
│           │   └── components/
│           │       ├── KpiCard.java
│           │       ├── RoundedPanel.java
│           │       ├── SidebarNavButton.java
│           │       ├── StatusBadgeRenderer.java
│           │       ├── AlertBanner.java
│           │       └── UIHelper.java
│           │
│           └── util/
│               └── KoneksiDB.java
│
├── docker-compose.yml
├── .env.example
├── db.properties.example
├── .gitignore
└── README.md
```

### Directory Description

| Directory | Description |
|---|---|
| `_docs/` | Project requirements, architecture diagrams, and development tracking |
| `database/` | SQL schema and initial database data |
| `lib/` | External Java libraries and JDBC drivers |
| `src/config/` | Database connection configuration |
| `src/dao/` | DAO interfaces and implementations |
| `src/model/` | Application entities and OOP hierarchy |
| `src/service/` | Business logic and application rules |
| `src/ui/` | Main desktop interface and reusable components |
| `src/util/` | Database utility classes |

---

## Prerequisites

Before running the application, make sure the following software is installed:

| Requirement | Version |
|---|---|
| Java Development Kit | JDK 21 |
| PostgreSQL | Compatible supported release |
| Docker Desktop | Recommended for database deployment |
| Docker Compose | Included with Docker Desktop |
| Git | Latest stable version |
| IntelliJ IDEA | Optional |

Verify the Java installation:

```powershell
java -version
javac -version
```

Verify Docker:

```powershell
docker --version
docker compose version
```

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/ariafatah0711/bwp.git

cd bwp
```

### 2. Configure Environment Variables

Copy the environment template:

**PowerShell:**

```powershell
Copy-Item .env.example .env
```

**Linux / macOS:**

```bash
cp .env.example .env
```

### 3. Start PostgreSQL Using Docker Compose

```bash
docker compose up -d
```

This starts the PostgreSQL database container.

The default container name is:

```text
bwp-postgres
```

The database is configured to initialize using:

```text
database/schema.sql
```

The initialization script runs automatically when PostgreSQL initializes a fresh data directory.

Check the container status:

```bash
docker compose ps
```

View database logs:

```bash
docker compose logs -f
```

### 4. Verify Database Connectivity

Connect directly to the PostgreSQL container:

```bash
docker exec -it bwp-postgres \
psql -U postgres -d bodyweight_planner
```

List database tables:

```sql
\dt
```

Inspect table structure:

```sql
\d users
```

Exit PostgreSQL:

```sql
\q
```

---

## Database Configuration

Bodyweight Planner supports environment-based database configuration and an alternative Java Properties configuration.

### Environment Variables

Default development configuration:

```properties
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=bodyweight_planner
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres
```

These settings are intended for local development.

Do not commit real database credentials or production secrets to Git.

### Alternative: Java Properties

The repository also provides:

```text
db.properties.example
```

Copy it to:

```text
db.properties
```

Configure the corresponding database properties according to the application's connection implementation.

The environment-variable and Java Properties approaches are alternative configuration mechanisms. Their actual precedence and loading behavior depend on the implementation of `DatabaseConnection`.

---

## Build and Run

The application can be compiled and executed directly from PowerShell without requiring Maven or Gradle.

### 1. Compile the Java Source Files

```powershell
javac -cp "lib/*" -d bin `
(Get-ChildItem -Recurse -Filter *.java src |
ForEach-Object { $_.FullName })
```

This command:

- Finds all Java source files in `src/`.
- Includes external JAR dependencies from `lib/`.
- Compiles the source files.
- Places compiled `.class` files inside `bin/`.

Repeat compilation whenever source code changes.

### 2. Test Database Connectivity

```powershell
java -cp "bin;lib\*" com.bodyweightplanner.util.KoneksiDB
```

### 3. Launch the Desktop Application

```powershell
java -cp "bin;lib\*" com.bodyweightplanner.ui.MainApp
```

---

## Running with IntelliJ IDEA

1. Open the repository directory in IntelliJ IDEA.
2. Configure the project SDK to **JDK 21**.
3. Mark the `src` directory as **Sources Root**.
4. Open **Project Structure → Modules → Dependencies**.
5. Add the following JAR files from `lib/`:
    - `flatlaf-3.8.jar`
    - `postgresql-42.7.14.jar`
6. Ensure the PostgreSQL database is running.
7. Configure the database connection.
8. Open `MainApp.java`.
9. Run the `main()` method.

---

## Application Modules

The desktop application consists of seven integrated pages.

| Module | Description |
|---|---|
| Dashboard | Centralized fitness and nutrition overview |
| User Management | User profile CRUD and calorie calculations |
| Food Management | Local food catalog CRUD |
| Meal Planning & Budget | Daily meal planning and cost calculations |
| Workout Management | Exercise catalog CRUD |
| Workout Scheduling | Weekly workout planning and tracking |
| Reports | Integrated SQL JOIN reporting |

---

## Development Guidelines

### Code Organization

Keep application responsibilities separated according to their respective layers.

- Models should represent application entities.
- DAO interfaces should define data access contracts.
- DAO implementations should contain SQL operations.
- Services should contain business rules and calculations.
- UI components should handle presentation and user interaction.
- Configuration classes should manage database connectivity.

### Database Operations

Use `PreparedStatement` for parameterized SQL queries.

Use try-with-resources to manage JDBC resources safely.

Use transactions when multiple related database operations must succeed or fail together.

### Git Workflow

Suggested development workflow:

```bash
git checkout -b feature/feature-name

git add .

git commit -m "feat: implement feature description"

git push origin feature/feature-name
```

Keep commits focused on individual features or fixes.

---

## Troubleshooting

### PostgreSQL Container Is Not Running

Check:

```bash
docker compose ps
```

Start the database:

```bash
docker compose up -d
```

### Database Connection Refused

Check whether PostgreSQL is running and verify:

- Host
- Port
- Database name
- Username
- Password

Check container logs:

```bash
docker compose logs postgres
```

### Database Tables Do Not Exist

The initialization script only runs automatically when the database data directory is first initialized.

If the database already exists, execute the schema manually when appropriate:

```bash
docker exec -i bwp-postgres \
psql -U postgres -d bodyweight_planner \
< database/schema.sql
```

Be aware that rerunning a schema script may cause errors or duplicate seed data if it is not designed to be idempotent.

### Reset Database

To remove the existing development database volume and initialize it again:

```bash
docker compose down -v

docker compose up -d
```

**Warning:** The `-v` option removes the associated Docker volumes and permanently deletes the stored database data.

### Java Class Not Found

Make sure the application has been compiled successfully and the classpath points to the correct output directory.

Example:

```powershell
java -cp "bin;lib\*" com.bodyweightplanner.ui.MainApp
```

### JDBC Driver Not Found

Ensure that the PostgreSQL JDBC driver is available:

```text
lib/postgresql-42.7.14.jar
```

Also verify that the JAR is included in the runtime classpath.

---

## Team Members

This project was collaboratively developed as part of an Object-Oriented Programming (PBO) academic project.

| Member | Role / Module | Main Responsibilities |
|---|---|---|
| **Rafan Asfa** | User Management & Calorie Calculator | `User`, `GoalType`, `UserDAO`, `UserDAOImpl`, `UserService`, BMR/TDEE |
| **Deni** | Local Food Catalog | `Food`, `FoodDAO`, `FoodDAOImpl` |
| **Andrean** | Meal Planning & Budget | `MealPlan`, `MealPlanItem`, `MealPlanDAO`, `MealPlanDAOImpl`, `NutritionService` |
| **Haidar** | Workout Catalog & Scheduling | `Workout`, `WorkoutSchedule`, workout DAOs, `WorkoutService` |
| **Aria Fatah** | Database, Connectivity, OOP Architecture & Main UI | ERD, `schema.sql`, Docker Compose, `DatabaseConnection`, `KoneksiDB`, OOP hierarchy, `ReportService`, `MainApp` |

---

## Documentation

Additional project documentation is available inside the `_docs/` directory.

| Document | Description |
|---|---|
| [Product Requirements Document](./_docs/PRD.md) | Functional requirements, product specifications, and database design |
| [Entity Relationship Diagram](./_docs/diagrams/erd.md) | PostgreSQL table relationships |
| [_docs/tickets/](./_docs/tickets/) | Active development tasks |
| [_docs/done/](./_docs/done/) | Completed development tasks |

---

## License

This project was developed as an academic Object-Oriented Programming project.

Unless a separate license file is provided, all rights are reserved by the respective project contributors.

---

**Bodyweight Planner**  
*Plan your meals. Manage your workouts. Track your fitness journey.*