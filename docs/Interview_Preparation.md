# Interview Preparation

**1. Four pillars of OOP?** Encapsulation (private fields + getters/setters, e.g. `LibraryItem`), Inheritance (`Book extends LibraryItem`), Polymorphism (each item type has its own loan days and fine), Abstraction (`abstract class LibraryItem`, `interface Manageable`).

**2. Overloading vs overriding?** Overloading: same name, different parameters, compile time (`search(int)` / `search(String)`). Overriding: subclass redefines a parent method, runtime (`getLoanDays()`).

**3. Checked vs unchecked exceptions?** Checked must be handled or declared (`ItemNotFoundException extends Exception`). Unchecked extend RuntimeException (`InvalidInputException`). `finally` always runs; it is used in `Main` to save data.

**4. try-with-resources?** Automatically closes resources implementing AutoCloseable; used with BufferedReader/BufferedWriter in `FileManager`.

**5. ArrayList vs HashSet vs HashMap?** ArrayList: ordered, allows duplicates. HashSet: unique elements, no order (unique categories). HashMap: key-value pairs, fast lookup by key (ID to item).

**6. How does HashMap work?** It uses `hashCode()` to find a bucket and `equals()` to match the key. Average get/put is O(1).

**7. Interface vs abstract class?** Interface: contract, a class can implement many. Abstract class: partial implementation with fields and constructors, single inheritance. Both are used here.

**8. File handling?** `java.nio.file.Files` with `BufferedReader` and `BufferedWriter` to read/write `library.txt`; backups are written with timestamps.

**9. Multithreading?** Runnable (`AutoSaveTask`) vs extending Thread (`BackupThread`). `synchronized` prevents two threads changing data together. `volatile` makes the stop flag visible. A daemon thread does not stop the program from exiting. `join()` waits for a thread to finish.

**10. Git and GitHub?** Git is a local version control tool; GitHub hosts repositories online. Commands: `git init`, `git add .`, `git commit -m`, `git remote add origin <url>`, `git push -u origin main`.

**11. Why static?** Belongs to the class, not objects (`objectsCreated` counter, factory method `create()`).

**12. What is `this`?** Reference to the current object, used to separate fields from parameters in constructors.
