# Library Management System - Project Report

## 1. Introduction
The Library Management System is a JavaFX-based desktop application developed to simplify the day-to-day operations of a library. The project helps manage books, members, and book circulation through a clean graphical interface backed by an SQLite database. It is designed for small to medium libraries that need a lightweight and easy-to-use system for maintaining records digitally.

## 2. Project Objective
The main objective of this project is to automate common library tasks that are difficult to manage manually. The system is intended to:

- maintain book records
- manage member details
- issue and return books
- calculate overdue fines automatically
- provide a dashboard view of current library activity

## 3. Technology Stack
- Programming Language: Java
- UI Framework: JavaFX
- Database: SQLite
- JDBC Driver: `sqlite-jdbc-3.45.1.0.jar`
- Styling: CSS (`resources/atelier.css`)
- Build/Run Support: Windows batch scripts (`run.bat`, `start-app.bat`)

## 4. Project Architecture
The project follows a simple layered design similar to the MVC pattern.

### 4.1 Model Layer
The model layer contains JavaFX property-based classes for:

- `Book`
- `Member`
- `Transaction`

These classes represent the core entities of the system and support easy binding with JavaFX table views.

### 4.2 Controller Layer
The controller layer handles application logic and database interaction:

- `BooksController` manages CRUD operations and search for books.
- `MembersController` manages CRUD operations and search for members.
- `TransactionsController` handles issue/return operations, active loans, and overdue fine calculation.
- `DashboardController` provides summary data for the dashboard.

### 4.3 View Layer
The view layer is responsible for the graphical user interface:

- `MainLayout` provides sidebar navigation and view switching.
- `DashboardView` shows statistics, recent transactions, and overdue items.
- `BooksView` manages the book catalog.
- `MembersView` manages member records.
- `TransactionsView` handles issue, return, active loans, and transaction history.
- `UiEffects` adds animations and hover effects for a better user experience.

### 4.4 Database Layer
The `DatabaseManager` class is implemented as a singleton and is responsible for:

- creating the database connection
- creating tables automatically on first run
- enabling foreign key constraints
- seeding sample data when the database is empty

## 5. Database Design
The application uses three main tables.

### 5.1 Books Table
Stores book information such as:

- book ID
- title
- author
- ISBN
- category
- total copies
- available copies
- added date

### 5.2 Members Table
Stores member details such as:

- member ID
- name
- email
- phone
- membership type
- status
- join date

### 5.3 Transactions Table
Stores circulation activity such as:

- transaction ID
- book ID
- member ID
- issue date
- due date
- return date
- fine amount
- status

Foreign key relationships connect transactions to books and members.

## 6. Functional Modules

### 6.1 Dashboard Module
The dashboard presents a summary of the library with:

- total number of books
- total number of members
- active loans
- overdue books
- recent transactions
- quick action buttons for major operations

### 6.2 Book Management Module
This module allows the librarian to:

- add new books
- edit book details
- delete one or multiple books
- search books by title, author, ISBN, or category
- monitor available and total copies

### 6.3 Member Management Module
This module allows the librarian to:

- add new members
- edit member details
- delete one or multiple members
- search members by name, email, or phone
- track membership type and member status

### 6.4 Transaction Management Module
This module supports:

- issuing books to active members
- returning books
- automatic due date generation
- automatic fine calculation for overdue returns
- viewing active loans
- viewing full transaction history

## 7. Working of the System
When the application starts, the database manager initializes the SQLite database and creates the required tables if they do not already exist. If the tables are empty, sample books and members are inserted automatically.

The main window then opens with a sidebar for navigation. Users can move between the dashboard, books, members, and transactions screens. Book and member data are shown in table format with search and refresh support. During book issue, only books with available copies and members with active status are shown. During return, the system checks the due date and applies a fine of Rs 5 per day if the book is returned late.

## 8. User Interface Highlights
- modern JavaFX desktop interface
- sidebar-based navigation
- styled cards, tables, and tabs
- form dialogs for data entry
- simple animations and hover effects
- color-coded availability, status, and fine indicators

## 9. Key Features
- user-friendly desktop interface
- automatic database creation
- sample data seeding on first run
- full CRUD support for books and members
- issue and return workflow
- overdue tracking and fine calculation
- dashboard summaries for quick monitoring
- local SQLite storage without requiring a separate database server

## 10. Advantages
- easy to run on a local computer
- suitable for academic and mini-project demonstrations
- simple project structure for learning JavaFX and JDBC
- low setup complexity because SQLite is embedded
- useful foundation for future expansion

## 11. Limitations
- no login or role-based authentication
- no report export feature
- no barcode or QR code integration
- limited validation and exception handling in some operations
- designed for desktop use only
- no cloud synchronization or multi-user concurrency handling

## 12. Future Enhancements
The project can be extended with:

- admin and librarian login system
- report generation in PDF or Excel
- email or SMS reminders for overdue books
- barcode-based issue and return process
- advanced search and filtering
- fine payment tracking
- backup and restore options
- online or network-based multi-user support

## 13. Conclusion
The Library Management System successfully demonstrates how JavaFX, SQLite, and JDBC can be combined to build a practical desktop application. It digitizes major library activities such as maintaining books, managing members, and recording transactions. The project is simple, functional, and suitable as an academic software project, while also leaving clear room for future improvements.
