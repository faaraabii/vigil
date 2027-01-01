# Vigil — CSE 2104 project declaration

Dec 16, 2026 · Farabi

**Vigil:** a secure exam management system with randomised papers and live proctoring. A Java 17 desktop application built with JavaFX; all data is stored in text files.

## 1. Team

Team of 4 members (allowed: 3 to 4).

| # | Member name | Student ID | Main responsibility |
| --- | --- | --- | --- |
| 1 | | | Users, question bank |
| 2 | | | Paper generation, exam scheduling, grading |
| 3 | | | Exam taking, proctoring, threads |
| 4 | | | Monitoring, results, analytics, GUI shell |

## 2. Problem statement

**Users.** Teachers who create and run exams, students who take them, and admins who manage accounts and courses.

**Problem.** Online and computer-based exams are easy to cheat in. Every student gets the same questions in the same order, so answers spread quickly. Teachers can't see what students are doing during an exam. A crash or power cut can wipe out a student's answers. Marking and analysing results by hand takes days, and teachers rarely learn which questions confused the class.

**Solution.** Vigil is one desktop application that covers the whole exam cycle. Teachers build a question bank and generate a different paper for each student. Students take timed exams that save their progress continuously. The app records suspicious activity and shows the teacher a live view of every exam in progress. Objective answers are graded automatically, and results come with analytics that show how each question performed.

## 3. The 10 features

| # | Feature | What the user can do |
| --- | --- | --- |
| 1 | User management | Role-based access for admins, teachers and students: register, log in and out, manage profiles; admins manage accounts and courses. |
| 2 | Question bank | Teachers create, edit, search and organise questions of different types, grouped by course, topic and difficulty. |
| 3 | Paper generation | Teachers build exam papers from the question bank using rules; papers can be randomised so that students receive different papers of similar difficulty. |
| 4 | Exam scheduling | Teachers set when an exam is available, its duration and which students may take it. |
| 5 | Exam taking | Students take a timed exam in a dedicated interface, with safeguards so that answers are not lost. |
| 6 | Proctoring | The application detects and records suspicious activity during an exam. |
| 7 | Exam monitoring | Teachers see a live view of ongoing exams and the progress and activity of each student. |
| 8 | Grading | Answers are evaluated automatically where possible, and teachers grade the rest manually. |
| 9 | Results | Teachers publish results and feedback; students view their scores. |
| 10 | Analytics | Teachers view reports and insights on exam performance at class and question level. |

## 4. Design overview

The code follows the model → service → ui layering from the course GUI guide: model and service classes contain no JavaFX code, so they can be tested from the console first.

### 4.1 Packages

| Package | Contents |
| --- | --- |
| `model` | `User`, `Admin`, `Teacher`, `Student`, `Course`, `Question` and its subclasses, `QuestionBank`, `Exam`, `ExamPaper`, `Attempt`, `Answer`, `ProctorEvent` and its subclasses, `Result` |
| `service` | `AuthService`, `QuestionService`, `PaperService`, `ExamService`, `ProctorService`, `MonitorService`, `GradingService`, `ResultService`, `AnalyticsService` |
| `storage` | `DataStore` (Singleton), `FileHandler`, `QuestionFactory` |
| `exception` | All user-defined exceptions |
| `ui` | JavaFX screens: login, admin panel, question bank, paper builder, exam screen, monitoring dashboard, grading screen, results, analytics |
| `util` | `IdGenerator`, `InputValidator`, `PasswordHasher`, `DateUtil` |

### 4.2 Main classes and hierarchies

- `abstract class User` (id, name, email, password hash) with abstract method `getDashboard()`; subclasses `Admin`, `Teacher`, `Student`.
- `abstract class Question` (id, text, topic, difficulty, marks) with abstract methods `evaluate(Answer)` and `isAutoGradable()`. Subclass `ChoiceQuestion` (abstract, holds options and a shuffle method) has subclasses `McqQuestion` and `TrueFalseQuestion`, giving a 3-level hierarchy. `ShortAnswerQuestion` extends `Question` directly and is graded manually.
- `abstract class ProctorEvent` (time, student, exam) with abstract method `getSeverity()`; subclasses `FocusLostEvent`, `FullscreenExitEvent`, `ClipboardEvent`. Each type contributes differently to a student's suspicion level.
- `Exam`, `ExamPaper` and `Attempt`: an `Exam` holds its schedule and paper rules; each `Student` gets one `ExamPaper`; an `Attempt` holds the student's `Answer`s, remaining time and recorded `ProctorEvent`s.
- `Course`, `QuestionBank`, `Result`.
- `interface Gradable { double grade(Answer a); }` implemented by `McqQuestion`, `TrueFalseQuestion`, `ShortAnswerQuestion` (manual grading stores the teacher's mark).
- `interface Searchable { boolean matches(String keyword); }` implemented by `Question`, `Exam`, `Student`, `Course`.
- `interface FileStorable { String toFileLine(); }` implemented by every class saved to a file.

### 4.3 Object relationships

| Relationship | Where | Multiplicity |
| --- | --- | --- |
| Composition | `ExamPaper` owns its ordered list of questions for one student | 1 to 1..* |
| Composition | `Attempt` owns its `Answer`s and `ProctorEvent`s (deleting an attempt deletes them) | 1 to 0..* |
| Aggregation | `QuestionBank` groups `Question`s of a course; a question can be reused in many exams | 1 to 0..* |
| Aggregation | `Course` groups `Student`s and `Exam`s | 1 to 0..* |
| Association | `Teacher` creates `Exam`s; `Student` takes `Exam`s through `Attempt`s | 1 to 0..*; 0..* to 0..* |
| Association | `Result` links a `Student` to an `Exam` | 1 to 1 |
| Dependency | Services use `InputValidator`, `FileHandler` and `IdGenerator` | — |

## 5. Mandatory OOP concepts: planned use

| # | Concept | Planned use (class and method) |
| --- | --- | --- |
| 1 | UML diagrams | Class diagram of all classes; activity diagram for "student takes an exam"; sequence diagram for "student loses window focus, teacher's dashboard is updated". |
| 2 | Classes and objects | Over 25 classes, each with one job, for example `McqQuestion`, `Attempt`, `PaperService`, `FileHandler`. |
| 3 | Encapsulation | All fields private. `Question.setMarks()` rejects zero or negative marks; `Exam.setDuration()` rejects non-positive durations; `Exam.setSchedule()` rejects an end before the start; `McqQuestion.setCorrectOption()` rejects an option that doesn't exist. |
| 4 | Constructors | `McqQuestion(text, options, correct)` chained with `this()` to a full constructor with topic and difficulty; short and full `Student` constructors, the full one used when loading from file. |
| 5 | Inheritance | `User` → `Admin`, `Teacher`, `Student`; `Question` → `ChoiceQuestion` → `McqQuestion`, `TrueFalseQuestion` (3 levels); `ProctorEvent` → 3 subclasses; `super(...)` in every subclass constructor. |
| 6 | Abstract class | `User`, `Question`, `ChoiceQuestion`, `ProctorEvent`. |
| 7 | Interface | `Gradable`, `Searchable`, `FileStorable`, each implemented by 3 or more classes. |
| 8 | Method overriding | `evaluate(Answer)` and `isAutoGradable()` in each question type; `getSeverity()` in each proctor event; `getDashboard()` in each user type; `toString()` with `@Override`. |
| 9 | Method overloading | `PaperService.generate(Exam)` and `generate(Exam, long seed)`; `QuestionService.search(String keyword)` and `search(String keyword, Difficulty level)`; `AnalyticsService.report(Exam)` and `report(Exam, Question)`. |
| 10 | Polymorphism | One `List<Question>` per paper, graded by calling `evaluate()` on each item; `List<ProctorEvent>` summed by `getSeverity()`; `List<Searchable>` for global search; no if-else on type. |
| 11 | Static members | `IdGenerator.nextId(String prefix)` with static counters; `static final int AUTOSAVE_SECONDS`; `static QuestionFactory.create(...)`. |
| 12 | Access specifiers and packages | Private fields, protected fields in `Question` and `ProctorEvent` used by subclasses, public service methods; 6 packages (Section 4.1). |
| 13 | Object relationships | Composition, aggregation, association and dependency as in Section 4.3, shown in the UML and the code. |
| 14 | Exception handling | User-defined exceptions (Section 6.1); `try/catch/finally` around all file reads and writes; services declare `throws`, the GUI catches and shows an alert. |
| 15 | File I/O | `FileHandler` uses `BufferedReader` / `FileReader` and `BufferedWriter` / `FileWriter` for the files in Section 7.2. |
| 16 | Strings and wrapper classes | `String.split("\\|")` to parse file lines; `Integer.parseInt()` and `Double.parseDouble()` for marks and durations; email and ID checks with `matches()`; `String.join()` for options. |
| 17 | Collections | `ArrayList<Question>`, `HashMap<String, User>` for login lookup, `HashMap<String, Attempt>` for monitoring, `Collections.shuffle()` for randomisation, `Comparator` to sort results. |
| 18 | Multithreading | Exam countdown timer, answer autosave, and the monitoring dashboard's refresh task (Section 7.1). |
| 19 | Graphics (GUI) | JavaFX: login screen, role-based main windows, `TableView` lists, forms with validation, built-in charts for analytics. |

## 6. Exceptions and design patterns

### 6.1 User-defined exceptions

| Exception | Thrown when |
| --- | --- |
| `InvalidInputException` | A field is empty, badly formatted or out of range |
| `AuthenticationException` | Login details are wrong |
| `UnauthorizedActionException` | A user tries an action their role doesn't allow, e.g. a student opening the question bank |
| `ExamNotAvailableException` | A student opens an exam before its start or after its end, or isn't allowed to take it |
| `ExamAlreadySubmittedException` | A student tries to change or resubmit a submitted exam |
| `InsufficientQuestionsException` | The question bank doesn't have enough questions to satisfy a paper's rules |
| `ItemNotFoundException` | A user, question, exam or attempt id doesn't exist |

### 6.2 Design patterns

#### Singleton: `DataStore`

- **(a) Problem:** all services need the same users, questions, exams and attempts; separate copies would go out of sync and the autosave thread could overwrite newer data.
- **(b) How it solves it:** `DataStore` has a private constructor and a static `getInstance()`, so the whole program shares one copy of the data.
- **(c) Classes involved:** `DataStore`, all service classes, the autosave task.
- **(d) Without the pattern:** each service would load its own copy from the files and save over the others' changes.

#### Factory: `QuestionFactory`

- **(a) Problem:** each line in `questions.txt`, and each choice in the "new question" drop-down, can be one of several question types.
- **(b) How it solves it:** `QuestionFactory.create(type, ...)` returns the right subclass as a `Question`.
- **(c) Classes involved:** `QuestionFactory`, `Question` and its subclasses, `FileHandler`, the question editor screen.
- **(d) Without the pattern:** the loader and the GUI would each need a long switch on type, repeated and changed every time a type is added.

#### Observer: proctoring and monitoring

- **(a) Problem:** when a proctoring event happens or a student's progress changes, the monitoring screen must update without the services knowing about JavaFX.
- **(b) How it solves it:** `ProctorService` and `MonitorService` keep a list of `ExamObserver` objects and call `update(attempt)` on each; the monitoring dashboard is an observer.
- **(c) Classes involved:** `ExamObserver` (interface), `ProctorService`, `MonitorService`, `MonitoringDashboard`.
- **(d) Without the pattern:** services would call GUI classes directly, mixing logic and display.

#### Strategy: paper generation

- **(a) Problem:** teachers need different ways to build papers: a fixed paper for everyone, fully random papers, or random papers balanced by difficulty.
- **(b) How it solves it:** a `PaperStrategy` interface with `FixedPaperStrategy`, `RandomPaperStrategy` and `BalancedPaperStrategy`; `PaperService` uses whichever strategy the teacher chooses.
- **(c) Classes involved:** `PaperStrategy`, its three implementations, `PaperService`, `Exam`.
- **(d) Without the pattern:** `PaperService` would hold one long method with an `if` for each generation mode, growing with every new mode.

## 7. Multithreading and data storage

### 7.1 Threads

All GUI updates from background threads go through `Platform.runLater()`, helper threads are daemon threads, and shared data is protected with `synchronized` methods, as the course GUI guide requires.

| Thread | Job |
| --- | --- |
| Exam timer | Counts down the remaining time every second, updates the timer label, and auto-submits when time runs out |
| Autosave | Saves the current attempt's answers and proctoring events every few seconds, so a crash or power cut loses almost nothing |
| Monitor refresh | On the teacher's dashboard, reads the attempt files of an ongoing exam every few seconds and updates each student's progress and activity |
| Start-up loading | Loads all data files off the GUI thread with a JavaFX `Task`, showing "Loading…" in the window |

### 7.2 Data storage

Text files only, one record per line, fields separated by `|`. Data is loaded at start-up, saved by the autosave thread, and saved again when the window closes.

| File | Holds |
| --- | --- |
| `users.txt` | Admins, teachers and students (a type field decides the class), with salted password hashes |
| `courses.txt` | Courses, their teachers and enrolled students |
| `questions.txt` | Questions of all types (a type field decides the class), with topic, difficulty and marks |
| `exams.txt` | Exams with schedule, duration, allowed students and paper rules |
| `papers/<examId>/<studentId>.txt` | The generated paper for each student: question order and option order |
| `attempts/<examId>/<studentId>.txt` | Each student's answers, remaining time, status and proctoring events, written by the autosave thread |
| `results.txt` | Marks per question, totals, teacher feedback and published status |

Because each attempt lives in its own file inside a shared attempts folder, the teacher's monitoring dashboard can follow every student's exam by reading those files. For the demo, the teacher window and several student windows run on one computer; the same design works across several computers if the data folder is on a shared network drive.

## 8. Testing plan

- Each feature tested with valid input, invalid input (empty fields, letters in number fields, negative marks or durations) and edge cases: a paper that needs more questions than the bank has, two students receiving different papers of equal total marks, opening an exam one second before it starts, time running out mid-answer, submitting twice.
- **Crash recovery:** close the program during an exam, reopen it, and check that answers and remaining time are restored.
- **File tests:** delete or corrupt a line in each file and check the program skips it with a warning instead of crashing.
- **Thread tests:** confirm autosave doesn't clash with a manual submit (`synchronized` save), and that the timer and monitor update the GUI only through `Platform.runLater()`.
- **Proctoring tests:** switch windows, leave fullscreen and try to paste during an exam, and check that each event is recorded and appears on the monitoring dashboard.

## 9. Work division

| Member | Classes and features |
| --- | --- |
| 1 | `User`, `Admin`, `Teacher`, `Student`, `Course`, `AuthService`, `Question` hierarchy, `QuestionBank`, `QuestionService`, `QuestionFactory`; features 1 and 2; Factory pattern |
| 2 | `Exam`, `ExamPaper`, `PaperService`, `PaperStrategy` and its implementations, `GradingService`, `Gradable`; features 3, 4 and 8; Strategy pattern |
| 3 | `Attempt`, `Answer`, `ExamService`, `ProctorEvent` hierarchy, `ProctorService`, exam timer and autosave threads; features 5 and 6; `DataStore` Singleton and `FileHandler` |
| 4 | `MonitorService`, `ResultService`, `AnalyticsService`, monitor refresh thread; features 7, 9 and 10; Observer pattern; JavaFX main window and shared screens |
| All | UML diagrams, exceptions in their own classes, testing, report sections, presentation |

## 10. Timeline

| Week | Milestone | Planned output |
| --- | --- | --- |
| 1 | Team and design | This declaration; UML class, activity and sequence diagrams |
| 2 | Core implementation | Model classes, hierarchies and interfaces; features 1, 2, 3 and 8 working in the console |
| 3 | Robustness | File I/O, custom exceptions, Singleton, Factory, Strategy and Observer applied; features 4, 5 and 6 working |
| 4 | Completion | All 10 features in the JavaFX GUI, threads, monitoring dashboard, full testing |
| 5 | Final submission | Source code and README on private GitHub, report, slides, demo and viva |

**Technical rules followed:** Java 17, JavaFX (built and run with Maven, `mvn javafx:run`), text files only, Java naming conventions, commented code, a private GitHub repository with the course teacher added, and regular commits from every member.
