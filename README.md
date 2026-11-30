# Student Management System (Enterprise Java Lab Project)

**Author:** Abhishek Kumar Bhatt  
**Course Code:** UCS067 (Enterprise Java)  
**Semester Lab Project**  

---

## About This Project

This is a REST API project built for my Enterprise Java lab practicals. The main goal of this project is to manage students and their courses using **Spring Boot**, **Spring Data JPA**, and a **MySQL** database.

Instead of writing everything in a single file, I followed the proper Spring Boot architecture by dividing the application into Controllers, Services, Repositories, and Entities. Throughout my lab sessions, I built this step-by-step: starting from a simple "Hello World" endpoint, then connecting to MySQL, adding table relationships, implementing input validation with custom error responses, writing automated test cases, and finally protecting the endpoints using Spring Security.

---

## Tech Stack Used

- **Java Version:** Java 21
- **Framework:** Spring Boot 4.x
- **ORM / Database Tool:** Spring Data JPA with Hibernate
- **Database:** MySQL 8.x
- **Validation:** Jakarta Validation (`@NotBlank`, `@Email`, `@Valid`)
- **Security:** Spring Security (HTTP Basic Authentication)
- **Testing:** JUnit 5 and Spring MockMvc
- **Build Tool:** Apache Maven

---

## What This Application Can Do

1. **Student CRUD Operations:** Supports adding a new student, viewing all students, getting a student by their ID, updating their name/email, and deleting a student from the database.
2. **Student & Course Relationship (One-to-Many):** One student can take multiple courses. When a student is deleted, all their associated courses are also automatically deleted from the database.
3. **Custom Search & Queries:** Search students by exact name, search students containing a keyword in their name, or search by email address without writing manual SQL queries.
4. **Pagination and Sorting:** Fetch student records page-by-page so the app doesn't load thousands of records at once, and sort student records alphabetically by name.
5. **Input Validation:** Prevents bad data from entering the database (like empty names or wrongly formatted emails).
6. **Clean Error Messages:** If someone sends invalid data, instead of throwing an ugly 500 error page with a huge stack trace, the API returns a neat JSON object with HTTP status 400.
7. **Basic Security:** Endpoints are protected with a username and password using Spring Security.
8. **Automated Unit/Integration Tests:** Built-in JUnit test cases to check if endpoints and validation rules work properly.

---

## Project Structure

Here is how the project files are organized:

```
src/main/java/com/example/ucs067/studentmanagement/
├── StudentManagementApplication.java      // Main class to run the Spring Boot app
├── Student.java                           // Student entity mapped to MySQL table
├── Course.java                            // Course entity mapped to MySQL table
├── controller/
│   └── HelloController.java               // Handles all API URL requests (GET, POST, etc.)
├── service/
│   └── StudentService.java                // Contains business logic and calls repository
├── repository/
│   ├── StudentRepository.java             // JPA repository for Student table queries
│   └── CourseRepository.java              // JPA repository for Course table queries
├── config/
│   └── SecurityConfig.java                // Spring Security rules and basic auth config
└── exception/
    └── GlobalExceptionHandler.java        // Catches validation errors and returns clean JSON
```

---

## How It Works Internally

### 1. Request Flow
When a user or frontend sends an HTTP request:
1. **Security Filter:** Spring Security checks if the user provided the correct username and password (`admin` / `admin123`). If not, it returns `401 Unauthorized` right away. (The `/hello` route is public, so anyone can access it).
2. **Controller (`HelloController`):** Receives the request and checks `@Valid` rules on the JSON payload.
3. **Service (`StudentService`):** Handles the core logic (checking if student exists, preparing updates, etc.).
4. **Repository (`StudentRepository`):** Communicates with MySQL using Hibernate/JPA.
5. **Database (MySQL):** Stores the rows in `students` and `course` tables.

### 2. Student and Course Relationship (One-to-Many)
In `Student.java`, I linked courses using `@OneToMany`:
```java
@OneToMany(mappedBy = "student", cascade = CascadeType.ALL, orphanRemoval = true)
@JsonManagedReference
private List<Course> courses = new ArrayList<>();
```
And in `Course.java`, I linked back using `@ManyToOne`:
```java
@ManyToOne
@JoinColumn(name = "student_id")
@JsonBackReference
private Student student;
```
`cascade = CascadeType.ALL` means if a student is deleted, Hibernate automatically deletes all their courses too.

### 3. Derived Queries
Instead of writing SQL statements like `SELECT * FROM students WHERE name = ?`, Spring Data JPA allows declaring method names in `StudentRepository.java`:
- `findByName(String name)`
- `findByNameContaining(String keyword)`
- `findByEmail(String email)`
Spring automatically creates the SQL queries behind the scenes.

### 4. Validation and Centralized Error Handling
In `Student.java`, I added validation annotations:
- `@NotBlank(message = "Student name is required")`
- `@Email(message = "Please provide a valid email address")`

In `GlobalExceptionHandler.java`, I used `@RestControllerAdvice` to catch `MethodArgumentNotValidException`. If someone sends empty fields, it returns HTTP 400 Bad Request with this clean response:
```json
{
  "name": "Student name is required",
  "email": "Please provide a valid email address"
}
```

### 5. Security Setup
In `SecurityConfig.java`, I created a `SecurityFilterChain` bean:
- CSRF is disabled because I am testing a REST API with cURL/Postman (not browser forms with cookies).
- `/hello` is allowed for everyone (`.permitAll()`).
- All other endpoints require authentication (`.anyRequest().authenticated()`).
- Enabled HTTP Basic Auth (`.httpBasic(withDefaults())`).

---

## Problems I Faced and How I Fixed Them

During the lab experiments, I ran into a few tricky bugs:

1. **Infinite Loop in JSON Response:**
   - *Problem:* When I first created the relationship between Student and Course, testing `GET /students` caused the server to crash with a `StackOverflowError`. This happened because Student had a list of Courses, and each Course pointed back to the Student, creating an endless loop in JSON.
   - *Fix:* I added `@JsonManagedReference` on the Student entity's course list and `@JsonBackReference` on the Course entity's student field. This tells Jackson to serialize courses under the student, but not loop back.

2. **Validation Error with Student ID (int vs Integer):**
   - *Problem:* In Experiment 7, I added `@Positive` on `private int id;`. But in Java, a primitive `int` defaults to `0` when not provided in the JSON body. When I tried to create a new student without an ID, validation failed because `0` is not positive!
   - *Fix:* In Experiment 8, I changed `int id` to `Integer id` with `@GeneratedValue(strategy = GenerationType.IDENTITY)`. Since `Integer` is an object, it can be `null`, allowing MySQL to auto-generate the ID.

3. **MySQL Foreign Key Error on Altering Table:**
   - *Problem:* When trying to set the student ID column to `AUTO_INCREMENT` in MySQL, it failed because the `course` table had a foreign key constraint pointing to it.
   - *Fix:* I had to drop the foreign key constraint first using `ALTER TABLE course DROP FOREIGN KEY ...`, then modify the student ID to `AUTO_INCREMENT`, and then add the foreign key constraint back.

---

## All API Endpoints

Credentials for protected endpoints: **Username:** `admin` | **Password:** `admin123`

| Method | Endpoint | Access | What it does |
| :--- | :--- | :--- | :--- |
| `GET` | `/` | Basic Auth | Shows author greeting message |
| `GET` | `/hello` | **Public** | Public test route (`Hello, Spring Boot!`) |
| `GET` | `/student` | Basic Auth | Returns a hardcoded student sample |
| `GET` | `/students` | Basic Auth | Gets all students from MySQL |
| `GET` | `/students/{id}` | Basic Auth | Gets a single student by ID |
| `POST` | `/students` | Basic Auth | Adds a new student (validated) |
| `PUT` | `/students/{id}` | Basic Auth | Updates student name/email (validated) |
| `DELETE` | `/students/{id}` | Basic Auth | Deletes a student and their courses |
| `GET` | `/students/search/name/{name}` | Basic Auth | Search student by exact name |
| `GET` | `/students/search/name/contains/{kw}` | Basic Auth | Search student by partial name |
| `GET` | `/students/search/email/{email}` | Basic Auth | Search student by email |
| `GET` | `/students/page?page=0&size=5` | Basic Auth | Get students in pages |
| `GET` | `/students/sort/name` | Basic Auth | Get students sorted alphabetically |
| `GET` | `/courses` | Basic Auth | View all courses in the database |
| `POST` | `/students/{id}/courses` | Basic Auth | Add a course to a specific student |

---

## How to Run This Project Locally

### Step 1: Start MySQL
Make sure MySQL is running on port 3306. Open MySQL Command Line or Workbench and create the database:
```sql
CREATE DATABASE studentDb;
```

### Step 2: Configure Database Credentials
Open `src/main/resources/application.properties` and put your MySQL username and password:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/studentDb
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

spring.security.user.name=admin
spring.security.user.password=admin123
```

### Step 3: Run the Application
Open terminal in the project folder and run:
```cmd
.\mvnw.cmd spring-boot:run
```
The app will start on port **`8081`**.

---

## How to Test

### 1. Automated Tests (JUnit)
You can run the tests directly in IntelliJ or run:
```cmd
.\mvnw.cmd test
```

### 2. Manual Testing using cURL (Windows CMD)

**Test 1: Check the public endpoint (no login needed):**
```cmd
curl -i http://localhost:8081/hello
```
*Result: HTTP 200 OK with "Hello, Spring Boot!"*

**Test 2: Try to access student list without logging in:**
```cmd
curl -i http://localhost:8081/students
```
*Result: HTTP 401 Unauthorized (Spring Security blocks it)*

**Test 3: Access student list with login credentials:**
```cmd
curl -i -u admin:admin123 http://localhost:8081/students
```
*Result: HTTP 200 OK with student records list*

**Test 4: Add a new student (POST):**
```cmd
curl -i -u admin:admin123 -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"name\":\"Karan Verma\",\"email\":\"karan@example.com\"}"
```
*Result: HTTP 200 OK with newly generated student ID*

**Test 5: Test validation with bad data (blank name and bad email):**
```cmd
curl -i -u admin:admin123 -X POST http://localhost:8081/students -H "Content-Type: application/json" -d "{\"name\":\"\",\"email\":\"not-an-email\"}"
```
*Result: HTTP 400 Bad Request with field error messages*

**Test 6: Update a student (PUT):**
```cmd
curl -i -u admin:admin123 -X PUT http://localhost:8081/students/1 -H "Content-Type: application/json" -d "{\"name\":\"Karan Sharma\",\"email\":\"karan.sharma@example.com\"}"
```

**Test 7: Add a course to student with ID 1:**
```cmd
curl -i -u admin:admin123 -X POST http://localhost:8081/students/1/courses -H "Content-Type: application/json" -d "{\"courseName\":\"Enterprise Java\",\"credits\":4}"
```

**Test 8: Delete student with ID 1:**
```cmd
curl -i -u admin:admin123 -X DELETE http://localhost:8081/students/1
```
