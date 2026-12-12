# Project Documentation – Library Management System

## 1. Problem Statement
Small libraries often track books on paper, which makes searching, issuing and fine calculation slow and error-prone. This project provides a simple console application that does these tasks.

## 2. Design
- **model** – data classes (`LibraryItem` abstract, `Book`, `Magazine`)
- **service** – business logic (`LibraryService`), file handling (`FileManager`), threads (`AutoSaveTask`, `BackupThread`)
- **exceptions** – custom exceptions
- **util** – safe console input (`InputHelper`)
- **app** – menu and user interaction (`Main`)

## 3. Data File Format
`ID,Type,Title,Author,Category,Year,IssuedTo,IssueDate` – one record per line; `-` means not issued. Lines starting with `#` are comments.

## 4. Business Rules
| Item | Loan period | Fine per late day |
|---|---|---|
| Book | 14 days | Rs.2 |
| Magazine | 7 days | Rs.1 |

Year must be between 1000 and the current year. Text fields cannot be empty or contain a comma. Duplicate IDs are rejected. An issued item cannot be issued again; an item that is not issued cannot be returned.

## 5. Exceptions
| Exception | Type | When |
|---|---|---|
| ItemNotFoundException | checked | ID not present |
| DuplicateItemException | checked | ID already exists |
| ItemNotAvailableException | checked | Wrong issue/return |
| InvalidInputException | unchecked | Invalid field value |

## 6. Threads
- `AutoSaveTask` – daemon thread, saves every 20 seconds when data changed
- `BackupThread` – creates a timestamped file in `data/backup/`
- Service methods are `synchronized` to avoid data races.

## 7. Git Workflow
`git init` → `git add` → `git commit` → `git remote add origin` → `git push`, with separate commits for model, service, app/data and documentation.
