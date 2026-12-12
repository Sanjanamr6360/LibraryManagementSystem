# Library Management System

## Project Title
**Library Management System** – a console-based Java application for a public library.

## Description
A menu-driven application that manages library books and magazines: add, view, search, update, delete, issue, return (with automatic late-fine calculation), reports and backups. Data is stored in a text file, so records are kept between runs.

**Author:** Sanjana M R | InternNova Java Internship – Final Project (Intern ID: INST26JP080011)

## Features
- Add, View All, Search (by ID or keyword), Update, Delete (with confirmation), Exit
- Issue and return items; late fine is calculated automatically (Book: 14 days, Rs.2/day; Magazine: 7 days, Rs.1/day)
- Category report using HashSet and HashMap; overdue items list
- Input validation with custom exceptions
- Auto-save in a background thread, and backup in a separate thread
- Data stored in `data/library.txt`

## Technologies Used
Java 21 (JDK), VS Code, Git and GitHub

## Java Concepts Used
| Concept | Where |
|---|---|
| Classes, objects, constructors, `this` | `LibraryItem`, `Book`, `Magazine` |
| Static variable and static methods | `LibraryItem.objectsCreated`, `LibraryItem.create()` |
| Inheritance | `Book` and `Magazine` extend `LibraryItem` |
| Polymorphism | Different loan days and fine per item type; overloaded `search(int)` / `search(String)` |
| Encapsulation | Private fields with validated getters/setters |
| Abstraction | `abstract class LibraryItem`, `interface Manageable<T>` |
| Exception handling | Custom checked and unchecked exceptions, try/catch/finally |
| Collections | `ArrayList`, `HashSet`, `HashMap`, `Comparator` |
| File handling | `FileManager` with `BufferedReader` / `BufferedWriter`, try-with-resources |
| Multithreading | `AutoSaveTask` (Runnable, daemon), `BackupThread` (Thread), `synchronized` methods |

## Project Structure
```
LibraryManagementSystem/
├── src/
│   ├── app/Main.java
│   ├── model/        LibraryItem.java, Book.java, Magazine.java
│   ├── service/      Manageable.java, LibraryService.java, FileManager.java, AutoSaveTask.java, BackupThread.java
│   ├── exceptions/   ItemNotFoundException.java, DuplicateItemException.java, ItemNotAvailableException.java, InvalidInputException.java
│   └── util/         InputHelper.java
├── data/library.txt
├── docs/             Project_Documentation.md, Interview_Preparation.md
├── screenshots/
├── .gitignore
└── README.md
```

## How to Run
Open the project folder in VS Code, open the terminal in the project root and run:
```
javac -d out -sourcepath src src/app/Main.java
java -cp out app.Main
```
(JDK 17 or above required.)

## Sample Output
```
==============================================
   SRINGERI PUBLIC LIBRARY MANAGEMENT SYSTEM
==============================================
8 item(s) loaded from data/library.txt

-------------------- MAIN MENU --------------------
 1. Add Item            6. Issue Item
 2. View All Items      7. Return Item (with fine)
 3. Search Item         8. Categories & Reports
 4. Update Item         9. Backup Data
 5. Delete Item         0. Exit
---------------------------------------------------
Enter your choice: 2
ID    Type      Title                      Author                 Category     Year  Status
201   BOOK      The Alchemist              Paulo Coelho           Novel        1988  Available
204   BOOK      Head First Java            Kathy Sierra           Programming  2005  Issued
```
More screenshots are in the `screenshots/` folder.

## Future Improvements
- Member management with login
- Database (MySQL/JDBC) instead of a text file
- GUI using JavaFX or Swing
- Reservation of issued books and email reminders for overdue items
