# Student Course Manager - Assignment Report

**Spring Boot Application for Managing Students and Courses**

---

**Submitted By:**  
**Name:** Rudraksh Nigotia  
**Roll No:** 2024EB01229

---

## Table of Contents

1. [Introduction](#introduction)
2. [Entity Relationship Design](#entity-relationship-design)
3. [Database Population](#database-population)
4. [Implementation Details](#implementation-details)
   - [Create Operation](#create-operation)
   - [Read Operation](#read-operation)
   - [Update Operation](#update-operation)
5. [Layer-wise Implementation](#layer-wise-implementation)
   - [Entity Layer](#entity-layer)
   - [Repository Layer](#repository-layer)
   - [Service Layer](#service-layer)
   - [Controller Layer](#controller-layer)
   - [View Layer](#view-layer)
6. [Testing](#testing)
7. [Screenshots](#screenshots)
8. [Challenges Faced and Solutions](#challenges-faced-and-solutions)
9. [GitHub Repository](#github-repository)
10. [Conclusion](#conclusion)

---

## 1. Introduction

This project is a Spring Boot web application designed to manage **Students** and **Courses**. The application implements three core CRUD operations: **Create**, **Read**, and **Update** for both entities. The system demonstrates a complete MVC architecture with proper separation of concerns across entity, repository, service, controller, and view layers.

**Technology Stack:**
- **Framework:** Spring Boot 2.7.18
- **Database:** H2 In-Memory Database
- **View Technology:** JSP with JSTL
- **Build Tool:** Maven
- **Testing:** JUnit 5, Mockito, Spring Boot Test
- **Java Version:** 1.8

---

## 2. Entity Relationship Design

### Entities

The application manages two entities:

#### **Course Entity**
- **Attributes:**
  - `id` (Long) - Primary Key, Auto-generated
  - `code` (String) - Unique course code (e.g., CS101)
  - `title` (String) - Course title
  - `instructor` (String) - Instructor name
  - `credits` (int) - Number of credits

#### **Student Entity**
- **Attributes:**
  - `id` (Long) - Primary Key, Auto-generated
  - `name` (String) - Student name
  - `email` (String) - Unique email address
  - `semester` (String) - Current semester
  - `course` (Course) - Foreign Key reference to Course

### Relationship

**One-to-Many Relationship:**
- One **Course** can have many **Students**
- Each **Student** belongs to exactly one **Course**

**JPA Annotations Used:**
- `@Entity` - Marks classes as JPA entities
- `@Id` - Designates primary key
- `@GeneratedValue(strategy = GenerationType.IDENTITY)` - Auto-increment primary key
- `@OneToMany(mappedBy = "course", cascade = CascadeType.ALL)` - One-to-many relationship on Course side
- `@ManyToOne(fetch = FetchType.LAZY)` - Many-to-one relationship on Student side
- `@JoinColumn(name = "course_id", nullable = false)` - Foreign key column
- `@Column` - Column constraints (nullable, unique, length)
- `@NotBlank`, `@Email`, `@Positive` - Validation annotations

### Entity Relationship Diagram

```
┌─────────────────┐         ┌─────────────────┐
│     COURSE      │         │     STUDENT     │
├─────────────────┤         ├─────────────────┤
│ id (PK)         │1       *│ id (PK)         │
│ code (UNIQUE)   │─────────│ name            │
│ title           │         │ email (UNIQUE)  │
│ instructor      │         │ semester        │
│ credits         │         │ course_id (FK)  │
└─────────────────┘         └─────────────────┘
```

---

## 3. Database Population

The application uses an **H2 in-memory database** for data storage. The database is automatically initialized on application startup.

### Configuration

**application.properties:**
```properties
spring.datasource.url=jdbc:h2:mem:student_course_db
spring.jpa.hibernate.ddl-auto=create
spring.jpa.defer-datasource-initialization=true
```

- `ddl-auto=create` - JPA creates tables automatically from entity definitions
- `defer-datasource-initialization=true` - Ensures tables are created before data.sql runs

### Sample Data

**data.sql** populates the database with:
- **10 Courses** - CS101 to CS305 covering various computer science subjects
- **10 Students** - Each enrolled in a different course

**Sample Course Data:**
```sql
INSERT INTO course (id, code, title, instructor, credits) VALUES
(1, 'CS101', 'Programming Fundamentals', 'Dr. Asha Mehta', 4),
(2, 'CS102', 'Data Structures', 'Prof. Rohan Sinha', 4),
...
```

**Sample Student Data:**
```sql
INSERT INTO student (id, name, email, semester, course_id) VALUES
(1, 'Ananya Sharma', 'ananya.sharma@example.com', 'Semester 1', 1),
(2, 'Rahul Verma', 'rahul.verma@example.com', 'Semester 2', 2),
...
```

---

## 4. Implementation Details

### Create Operation

#### Student Creation
**Form:** `student-form.jsp`
- Input fields: Name, Email, Semester, Course (dropdown)
- Validation: All fields required, email format validation
- Submit to: `POST /students`

**Controller Method:**
```java
@PostMapping("/students")
public String createStudent(@Valid @ModelAttribute("student") Student student,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {
    if (bindingResult.hasErrors()) {
        model.addAttribute("courses", courseService.findAll());
        return "student-form";
    }
    try {
        studentService.save(student);
        redirectAttributes.addFlashAttribute("successMessage", "Student saved successfully.");
        return "redirect:/students";
    } catch (DataIntegrityViolationException ex) {
        bindingResult.rejectValue("email", "duplicate", "Email must be unique.");
        return "student-form";
    }
}
```

**Exception Handling:**
- Validation errors are displayed on the form
- `DataIntegrityViolationException` catches duplicate email violations
- User-friendly error messages guide correction

#### Course Creation
**Form:** `course-form.jsp`
- Input fields: Code, Title, Instructor, Credits
- Validation: All fields required, credits must be positive
- Submit to: `POST /courses`

**Exception Handling:**
- Duplicate course code violations are caught and displayed
- Validation ensures data integrity

---

### Read Operation

#### Student List View
**URL:** `/students`
**View:** `students.jsp`

**Controller Method:**
```java
@GetMapping("/students")
public String listStudents(Model model) {
    model.addAttribute("students", studentService.findAll());
    model.addAttribute("studentCourseDetails", studentService.findStudentCourseDetails());
    return "students";
}
```

**Features:**
- Displays all students in a table
- Shows student details with course information
- Provides "Edit" links for each student
- Displays custom inner join query results

#### Course List View
**URL:** `/courses`
**View:** `courses.jsp`

**Features:**
- Displays all courses in a table
- Shows course code, title, instructor, and credits
- Provides "Edit" links for each course

#### Custom Inner Join Query

**Repository Method:**
```java
@Query("select s.name as studentName, s.email as studentEmail, s.semester as semester, " +
        "c.code as courseCode, c.title as courseTitle " +
        "from Student s inner join s.course c order by s.id")
List<StudentCourseView> findStudentCourseDetails();
```

**Projection Interface:**
```java
public interface StudentCourseView {
    String getStudentName();
    String getStudentEmail();
    String getSemester();
    String getCourseCode();
    String getCourseTitle();
}
```

This custom JPQL query performs an **inner join** between Student and Course entities, returning a combined view of student and course information. The results are displayed in a separate table on the students page.

---

### Update Operation

#### Student Update
**URL:** `GET /students/edit/{id}`
**Form:** `student-form.jsp` (reused with pre-filled data)

**Controller Methods:**
```java
@GetMapping("/students/edit/{id}")
public String showUpdateForm(@PathVariable Long id, Model model) {
    model.addAttribute("student", studentService.findById(id));
    model.addAttribute("courses", courseService.findAll());
    model.addAttribute("formTitle", "Update Student");
    return "student-form";
}

@PostMapping("/students/update/{id}")
public String updateStudent(@PathVariable Long id,
                            @Valid @ModelAttribute("student") Student student,
                            BindingResult bindingResult,
                            RedirectAttributes redirectAttributes,
                            Model model) {
    if (bindingResult.hasErrors()) {
        student.setId(id);
        return "student-form";
    }
    try {
        student.setId(id);
        studentService.save(student);
        redirectAttributes.addFlashAttribute("successMessage", "Student updated successfully.");
        return "redirect:/students";
    } catch (DataIntegrityViolationException ex) {
        bindingResult.rejectValue("email", "duplicate", "Email must be unique.");
        return "student-form";
    }
}
```

**Process:**
1. User clicks "Edit" link on student list
2. Form loads with existing student data
3. User modifies fields and submits
4. Controller validates and saves updated data
5. Success message displayed on redirect

#### Course Update
Similar implementation for courses with validation and exception handling.

---

## 5. Layer-wise Implementation

### Entity Layer

**Course.java:**
```java
@Entity
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Course code is required")
    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @NotBlank(message = "Course title is required")
    @Column(nullable = false, length = 100)
    private String title;

    @NotBlank(message = "Instructor name is required")
    @Column(nullable = false, length = 80)
    private String instructor;

    @Positive(message = "Credits must be positive")
    @Column(nullable = false)
    private int credits;

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL)
    private List<Student> students = new ArrayList<>();
    
    // Getters and setters
}
```

**Student.java:**
```java
@Entity
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Student name is required")
    @Column(nullable = false, length = 80)
    private String name;

    @Email(message = "Enter a valid email address")
    @NotBlank(message = "Email is required")
    @Column(nullable = false, unique = true, length = 120)
    private String email;

    @NotBlank(message = "Semester is required")
    @Column(nullable = false, length = 20)
    private String semester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;
    
    // Getters and setters
}
```

---

### Repository Layer

**StudentRepository.java:**
```java
public interface StudentRepository extends JpaRepository<Student, Long> {
    @Query("select s.name as studentName, s.email as studentEmail, s.semester as semester, " +
            "c.code as courseCode, c.title as courseTitle " +
            "from Student s inner join s.course c order by s.id")
    List<StudentCourseView> findStudentCourseDetails();
}
```

**CourseRepository.java:**
```java
public interface CourseRepository extends JpaRepository<Course, Long> {
}
```

**Key Features:**
- Extends `JpaRepository` for built-in CRUD operations
- Custom query method using `@Query` annotation
- JPQL for database-independent queries
- Projection interface for custom result mapping

---

### Service Layer

**StudentService.java:**
```java
@Service
public class StudentService {
    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public List<Student> findAll() {
        return studentRepository.findAll();
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public List<StudentCourseView> findStudentCourseDetails() {
        return studentRepository.findStudentCourseDetails();
    }
}
```

**CourseService.java:**
```java
@Service
public class CourseService {
    private final CourseRepository courseRepository;

    public CourseService(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    public List<Course> findAll() {
        return courseRepository.findAll();
    }

    public Course findById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + id));
    }

    public Course save(Course course) {
        return courseRepository.save(course);
    }
}
```

**Key Features:**
- `@Service` annotation for Spring component scanning
- Constructor-based dependency injection
- Business logic encapsulation
- Exception handling for not-found scenarios

---

### Controller Layer

**StudentController.java:**
- Handles all student-related HTTP requests
- Methods: list, create form, create, update form, update
- Uses `@Valid` for validation
- `BindingResult` for error handling
- `RedirectAttributes` for flash messages
- Model binding with JSP views

**CourseController.java:**
- Handles all course-related HTTP requests
- Similar structure to StudentController
- Proper exception handling for data integrity

**HomeController.java:**
```java
@Controller
public class HomeController {
    @GetMapping("/")
    public String home() {
        return "redirect:/students";
    }
}
```

**Key Features:**
- `@Controller` annotation for Spring MVC
- RESTful URL patterns
- Proper HTTP method usage (GET for display, POST for submission)
- Data binding between model and view
- Flash attributes for success messages

---

### View Layer

#### JSP Pages

**students.jsp:**
- Displays list of all students
- Shows inner join query results
- Edit links for each student
- "Add New Student" button
- Success message display
- Styled with CSS

**student-form.jsp:**
- Reusable form for create and update
- Dynamic form title
- Course dropdown populated from database
- Validation error display
- Field-level error messages

**courses.jsp:**
- Displays list of all courses
- Edit links for each course
- "Add New Course" button
- Clean table layout

**course-form.jsp:**
- Reusable form for create and update
- All course fields
- Validation support

#### CSS Styling

**styles.css:**
- Professional color scheme
- Responsive table design
- Form styling with proper spacing
- Button hover effects
- Error message styling
- Success message styling

**Key Features:**
- JSTL tags for iteration and conditionals
- Expression Language (EL) for data binding
- Form validation error display
- Clean, user-friendly interface
- Consistent styling across pages

---

## 6. Testing

### Unit Tests Implemented

#### Repository Layer Test

**StudentRepositoryTest.java:**
```java
@DataJpaTest
class StudentRepositoryTest {
    @Autowired
    private StudentRepository studentRepository;

    @Test
    void testJoinQuery() {
        List<StudentCourseView> results = studentRepository.findStudentCourseDetails();
        
        assertThat(results).hasSize(10);
        assertThat(results).extracting(StudentCourseView::getStudentName)
                .contains("Ananya Sharma");
        assertThat(results).extracting(StudentCourseView::getCourseCode)
                .contains("CS101");
    }
}
```

**Purpose:** Tests the custom inner join query
**Framework:** `@DataJpaTest` for repository testing
**Assertions:** Verifies result count and data accuracy

---

#### Service Layer Tests

**StudentServiceTest.java:**
```java
@ExtendWith(MockitoExtension.class)
class StudentServiceTest {
    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void testFindById() {
        Student student = new Student();
        student.setId(1L);
        student.setName("Ananya Sharma");
        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        Student result = studentService.findById(1L);

        assertThat(result.getName()).isEqualTo("Ananya Sharma");
    }

    @Test
    void testFindByIdNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.findById(99L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Student not found");
    }

    @Test
    void testSaveStudent() {
        Student student = new Student();
        student.setName("Saved Student");
        when(studentRepository.save(student)).thenReturn(student);

        Student result = studentService.save(student);

        assertThat(result.getName()).isEqualTo("Saved Student");
        verify(studentRepository).save(student);
    }

    @Test
    void testJoinQueryService() {
        when(studentRepository.findStudentCourseDetails())
                .thenReturn(Collections.emptyList());

        List<StudentCourseView> result = studentService.findStudentCourseDetails();

        assertThat(result).isEmpty();
        verify(studentRepository).findStudentCourseDetails();
    }
}
```

**CourseServiceTest.java:**
```java
@ExtendWith(MockitoExtension.class)
class CourseServiceTest {
    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CourseService courseService;

    @Test
    void testFindById() {
        Course course = new Course();
        course.setId(1L);
        course.setCode("CS101");
        when(courseRepository.findById(1L)).thenReturn(Optional.of(course));

        Course result = courseService.findById(1L);

        assertThat(result.getCode()).isEqualTo("CS101");
    }

    @Test
    void testFindByIdNotFound() {
        when(courseRepository.findById(44L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> courseService.findById(44L))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Course not found");
    }

    @Test
    void testSaveCourse() {
        Course course = new Course();
        course.setCode("CS999");
        when(courseRepository.save(course)).thenReturn(course);

        Course result = courseService.save(course);

        assertThat(result.getCode()).isEqualTo("CS999");
        verify(courseRepository).save(course);
    }
}
```

### Testing Framework

- **JUnit 5** - Test execution framework
- **Mockito** - Mocking framework for unit tests
- **AssertJ** - Fluent assertion library
- **@DataJpaTest** - Repository layer testing with embedded database
- **@ExtendWith(MockitoExtension.class)** - Mockito integration with JUnit 5

### Test Coverage

✅ Repository custom query method
✅ Service layer find operations
✅ Service layer save operations
✅ Exception handling for not-found scenarios
✅ Mock verification for method calls

### Running Tests

```bash
.\mvnw.cmd test
```

All tests pass successfully, ensuring the robustness of repository and service layers.

---

## 7. Screenshots

### Students List Page
![Students List](screenshots/students-list.png)

**Features shown:**
- Complete list of all students
- Student details with course information
- Inner join query results table
- Edit links for each student
- "Add New Student" button

---

### Add Student Form
![Add Student](screenshots/add-student.png)

**Features shown:**
- Form fields for student information
- Course dropdown selection
- Validation requirements
- Submit button

---

### Update Student Form
![Update Student](screenshots/update-student.png)

**Features shown:**
- Pre-filled form with existing student data
- Ability to modify all fields
- Update button

---

### Courses List Page
![Courses List](screenshots/courses-list.png)

**Features shown:**
- Complete list of all courses
- Course details (code, title, instructor, credits)
- Edit links for each course
- "Add New Course" button

---

### Add Course Form
![Add Course](screenshots/add-course.png)

**Features shown:**
- Form fields for course information
- Validation requirements
- Submit button

---

### Update Course Form
![Update Course](screenshots/update-course.png)

**Features shown:**
- Pre-filled form with existing course data
- Ability to modify all fields
- Update button

---

## 8. Challenges Faced and Solutions

### Challenge 1: JSP Configuration in Spring Boot

**Problem:** JSP pages were not rendering correctly in Spring Boot application.

**Solution:**
- Added `tomcat-embed-jasper` dependency to pom.xml
- Added `jstl` dependency for JSP Standard Tag Library
- Configured view resolver in application.properties:
  ```properties
  spring.mvc.view.prefix=/WEB-INF/jsp/
  spring.mvc.view.suffix=.jsp
  ```
- Placed JSP files in `src/main/webapp/WEB-INF/jsp/` directory

---

### Challenge 2: Data Initialization Timing

**Problem:** Sample data from data.sql was being inserted before JPA created the tables, causing errors.

**Solution:**
- Added configuration property:
  ```properties
  spring.jpa.defer-datasource-initialization=true
  ```
- This ensures JPA creates tables first, then data.sql runs

---

### Challenge 3: Handling Duplicate Data

**Problem:** Need to prevent duplicate emails for students and duplicate course codes.

**Solution:**
- Added `unique = true` constraint in entity annotations:
  ```java
  @Column(nullable = false, unique = true)
  private String email;
  ```
- Implemented exception handling in controllers:
  ```java
  catch (DataIntegrityViolationException ex) {
      bindingResult.rejectValue("email", "duplicate", "Email must be unique.");
  }
  ```
- Display user-friendly error messages on forms

---

### Challenge 4: Form Reusability

**Problem:** Needed separate forms for create and update operations.

**Solution:**
- Created reusable forms (student-form.jsp, course-form.jsp)
- Used dynamic form titles passed from controller
- Conditional form action based on operation:
  ```jsp
  <form action="${student.id != null ? '/students/update/' + student.id : '/students'}" method="post">
  ```
- Pre-filled form fields for update operation

---

### Challenge 5: Custom Query Result Mapping

**Problem:** Inner join query needed to return combined data from both entities.

**Solution:**
- Created projection interface `StudentCourseView`
- Used JPQL with explicit field selection
- Mapped query results to interface methods
- Displayed results in separate table on JSP page

---

## 9. GitHub Repository

**Repository URL:** [Add your GitHub repository URL here]

### Repository Contents:
- Complete source code
- Maven configuration (pom.xml)
- Database initialization scripts
- JSP views and CSS styling
- Unit tests
- Documentation (README.md)
- Screenshots

### How to Run:

1. **Clone the repository:**
   ```bash
   git clone [your-repo-url]
   cd student-course-manager
   ```

2. **Run the application:**
   ```bash
   .\mvnw.cmd spring-boot:run
   ```

3. **Access the application:**
   ```
   http://localhost:8080/students
   ```

4. **Run tests:**
   ```bash
   .\mvnw.cmd test
   ```

5. **Access H2 Console (optional):**
   ```
   http://localhost:8080/h2-console
   JDBC URL: jdbc:h2:mem:student_course_db
   Username: sa
   Password: (leave blank)
   ```

---

## 10. Conclusion

This Spring Boot application successfully demonstrates the implementation of a complete MVC architecture for managing Students and Courses. The project fulfills all assignment requirements:

### Requirements Met:

1. **Entity Classes:** Properly defined with JPA annotations and relationships
2. **Repository Layer:** Extends JpaRepository with custom inner join query
3. **Service Layer:** Implements business logic with proper exception handling
4. **Controller Layer:** Handles HTTP requests with validation and data binding
5. **View Layer:** JSP pages with JSTL, styled with CSS
6. **Database Population:** 10 records each in Course and Student tables
7. **Create Operation:** Forms with validation and exception handling
8. **Read Operation:** List views with custom join query results
9. **Update Operation:** Pre-filled forms with data modification capability
10. **Testing:** Unit tests for repository and service layers using JUnit and Mockito

### Key Achievements:

- **Clean Architecture:** Clear separation of concerns across layers
- **Data Integrity:** Unique constraints and validation
- **User Experience:** Intuitive interface with error handling
- **Code Quality:** Well-structured, maintainable code
- **Testing:** Comprehensive unit tests ensuring reliability
- **Documentation:** Complete with screenshots and explanations

### Technologies Demonstrated:

- Spring Boot framework
- Spring Data JPA
- Spring MVC
- JSP and JSTL
- H2 Database
- Maven build tool
- JUnit 5 and Mockito
- Bean Validation
- Exception handling

This project provides a solid foundation for understanding Spring Boot application development and can be extended with additional features such as delete operations, pagination, search functionality, and more complex business logic.

---

**End of Report**
