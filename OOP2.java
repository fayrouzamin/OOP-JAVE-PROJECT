package oop2;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class OOP2 {
    public static void main(String[] args) {
    University alexU = new University("Alexandria");
    
    // Load data from files
    alexU.loadAllData();
    
    // Check if we have any users
    if (alexU.getUserCount() == 0) {
        // Create a test student if no users exist
        AdminStaff admin = new AdminStaff("admin1", "admin", "adminpass", "Admin", "admin@uni.edu", "000", "A1", "Admin", "Manager");
        Student testStudent = admin.registerStudent("stu1", "student1", "pass1234", "Test Student", 
                                                  "student@uni.edu", "123", "S001", "2023-09-01");
        alexU.addUser(admin);
        alexU.addUser(testStudent);
        System.out.println("Created test users (admin/adminpass and student1/pass1234)");
    }
    
    // Now try logging in
    User loggedInUser = alexU.login("student1", "pass1234");
    
    if (loggedInUser != null) {
        loggedInUser.displayMenu();
        
        if (loggedInUser instanceof Student) {
            Student student = (Student) loggedInUser;
            student.calculateGPA();
            
            Course course = new Course("CS105", "OOP II", "Advanced Java", 3, "Tue 12-2", 30);
            alexU.addCourse(course);
            
            student.registerForCourse(course);
            student.viewGrades();
            student.calculateGPA();
        }
    }
    
    // Save data back to files
    alexU.saveAllData();
}}


abstract class User {
    private String userId;
    private String username;
    private String password;
    private String name;
    private String email;
    private String contactInfo;

    public User(String userId, String username, String password, String name, String email, String contactInfo) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.name = name;
        this.email = email;
        this.contactInfo = contactInfo;
    }

    // Getters and setters
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { 
        if (password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            return;
        }
        this.password = password; 
    }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getContactInfo() { return contactInfo; }
    public void setContactInfo(String contactInfo) { this.contactInfo = contactInfo; }

    public boolean login(String enteredUsername, String enteredPassword) {
        return this.username.equals(enteredUsername) && this.password.equals(enteredPassword);
    }

    public void logout() {
        System.out.println(name + " has been logged out.");
    }

    public void updateProfile(String name, String email, String contactInfo) {
        this.name = name;
        this.email = email;
        this.contactInfo = contactInfo;
        System.out.println("Profile updated successfully.");
    }

    public abstract void displayMenu();
}

class Student extends User {
    private String studentId;
    private String admissionDate;
    private String academicStatus;
    private Course[] enrolledCourses;
    private int courseCount;
    private double gpa;

    public Student(String userId, String username, String password, String name, String email, 
                  String contactInfo, String studentId, String admissionDate) {
        super(userId, username, password, name, email, contactInfo);
        this.studentId = studentId;
        this.admissionDate = admissionDate;
        this.academicStatus = "Active";
        this.enrolledCourses = new Course[10];
        this.courseCount = 0;
        this.gpa = 0.0;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getAdmissionDate() { return admissionDate; }
    public void setAdmissionDate(String admissionDate) { this.admissionDate = admissionDate; }

    public String getAcademicStatus() { return academicStatus; }
    public void setAcademicStatus(String academicStatus) { this.academicStatus = academicStatus; }

    public double getGpa() { return gpa; }

    public boolean registerForCourse(Course course) {
        for (int i = 0; i < courseCount; i++) {
            if (enrolledCourses[i].getCourseId().equals(course.getCourseId())) {
                System.out.println("Already enrolled in this course.");
                return false;
            }
        }
        
        if (course.getAvailableSeats() <= 0) {
            System.out.println("Course is full.");
            return false;
        }
        
        if (courseCount < enrolledCourses.length) {
            enrolledCourses[courseCount] = course;
            courseCount++;
            course.addStudent(this);
            System.out.println("Successfully registered for " + course.getTitle());
            return true;
        } else {
            System.out.println("Cannot register for more courses. Maximum limit reached.");
            return false;
        }
    }

    public boolean dropCourse(Course course) {
        for (int i = 0; i < courseCount; i++) {
            if (enrolledCourses[i].getCourseId().equals(course.getCourseId())) {
                for (int j = i; j < courseCount - 1; j++) {
                    enrolledCourses[j] = enrolledCourses[j + 1];
                }
                enrolledCourses[courseCount - 1] = null;
                courseCount--;
                course.removeStudent(this);
                System.out.println("Successfully dropped " + course.getTitle());
                return true;
            }
        }
        System.out.println("Not enrolled in this course.");
        return false;
    }

    public void viewGrades() {
        if (courseCount == 0) {
            System.out.println("Not enrolled in any courses.");
            return;
        }
        
        System.out.println("\n--- Grades for " + getName() + " ---");
        for (int i = 0; i < courseCount; i++) {
            Course course = enrolledCourses[i];
            System.out.println(course.getTitle() + ": " + course.getGradeForStudent(this));
        }
    }

    public void calculateGPA() {
        if (courseCount == 0) {
            gpa = 0.0;
            System.out.println("GPA: 0.0 (No courses taken)");
            return;
        }
        
        double totalPoints = 0.0;
        int totalCredits = 0;
        
        for (int i = 0; i < courseCount; i++) {
            Course course = enrolledCourses[i];
            String grade = course.getGradeForStudent(this);
            
            double points = 0.0;
            switch (grade) {
                case "A": points = 4.0; break;
                case "B": points = 3.0; break;
                case "C": points = 2.0; break;
                case "D": points = 1.0; break;
                case "F": points = 0.0; break;
                default: points = 0.0;
            }
            
            totalPoints += points * course.getCreditHours();
            totalCredits += course.getCreditHours();
        }
        
        gpa = totalCredits > 0 ? totalPoints / totalCredits : 0.0;
        System.out.println("GPA: " + String.format("%.2f", gpa));
    }

    @Override
    public void displayMenu() {
        System.out.println("\n--- Student Menu ---");
        System.out.println("1. Register for Course");
        System.out.println("2. Drop Course");
        System.out.println("3. View Grades");
        System.out.println("4. Calculate GPA");
        System.out.println("5. Update Profile");
        System.out.println("6. Logout");
    }

    @Override
    public String toString() {
        return "Student ID: " + studentId + ", Name: " + getName() + ", Status: " + academicStatus;
    }
}

class Faculty extends User {
    private String facultyId;
    private String department;
    private String expertise;
    private Course[] coursesTeaching;
    private int courseCount;

    public Faculty(String userId, String username, String password, String name, String email, 
                   String contactInfo, String facultyId, String department, String expertise) {
        super(userId, username, password, name, email, contactInfo);
        this.facultyId = facultyId;
        this.department = department;
        this.expertise = expertise;
        this.coursesTeaching = new Course[5];
        this.courseCount = 0;
    }

    public String getFacultyId() { return facultyId; }
    public void setFacultyId(String facultyId) { this.facultyId = facultyId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getExpertise() { return expertise; }
    public void setExpertise(String expertise) { this.expertise = expertise; }

    public boolean assignCourse(Course course) {
        if (courseCount < coursesTeaching.length) {
            for (int i = 0; i < courseCount; i++) {
                if (coursesTeaching[i].getCourseId().equals(course.getCourseId())) {
                    System.out.println("Already teaching this course.");
                    return false;
                }
            }
            
            coursesTeaching[courseCount] = course;
            courseCount++;
            course.setInstructor(this);
            System.out.println(getName() + " assigned to teach " + course.getTitle());
            return true;
        } else {
            System.out.println("Cannot teach more courses. Maximum limit reached.");
            return false;
        }
    }

    public boolean removeCourse(Course course) {
        for (int i = 0; i < courseCount; i++) {
            if (coursesTeaching[i].getCourseId().equals(course.getCourseId())) {
                for (int j = i; j < courseCount - 1; j++) {
                    coursesTeaching[j] = coursesTeaching[j + 1];
                }
                coursesTeaching[courseCount - 1] = null;
                courseCount--;
                course.setInstructor(null);
                System.out.println("Successfully removed from teaching " + course.getTitle());
                return true;
            }
        }
        System.out.println("Not teaching this course.");
        return false;
    }

    public void assignGrades(Course course, Student student, String grade) {
        boolean teachingCourse = false;
        for (int i = 0; i < courseCount; i++) {
            if (coursesTeaching[i].getCourseId().equals(course.getCourseId())) {
                teachingCourse = true;
                break;
            }
        }
        
        if (teachingCourse) {
            course.assignGrade(student, grade);
            System.out.println("Grade assigned successfully.");
        } else {
            System.out.println("You are not authorized to assign grades for this course.");
        }
    }

    public void viewStudentRoster(Course course) {
        boolean teachingCourse = false;
        for (int i = 0; i < courseCount; i++) {
            if (coursesTeaching[i].getCourseId().equals(course.getCourseId())) {
                teachingCourse = true;
                break;
            }
        }
        
        if (teachingCourse) {
            course.displayEnrolledStudents();
        } else {
            System.out.println("You are not authorized to view the roster for this course.");
        }
    }

    public void displayCoursesTeaching() {
        if (courseCount == 0) {
            System.out.println("Not teaching any courses.");
            return;
        }
        
        System.out.println("\n--- Courses taught by " + getName() + " ---");
        for (int i = 0; i < courseCount; i++) {
            System.out.println((i + 1) + ". " + coursesTeaching[i].getTitle());
        }
    }

    @Override
    public void displayMenu() {
        System.out.println("\n--- Faculty Menu ---");
        System.out.println("1. View Courses Teaching");
        System.out.println("2. View Student Roster");
        System.out.println("3. Assign Grades");
        System.out.println("4. Update Profile");
        System.out.println("5. Logout");
    }

    @Override
    public String toString() {
        return "Faculty ID: " + facultyId + ", Name: " + getName() + ", Department: " + department;
    }
}

class AdminStaff extends User {
    private String staffId;
    private String department;
    private String role;

    public AdminStaff(String userId, String username, String password, String name, String email, 
                      String contactInfo, String staffId, String department, String role) {
        super(userId, username, password, name, email, contactInfo);
        this.staffId = staffId;
        this.department = department;
        this.role = role;
    }

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public Student registerStudent(String userId, String username, String password, String name, 
                                 String email, String contactInfo, String studentId, String admissionDate) {
        Student student = new Student(userId, username, password, name, email, contactInfo, studentId, admissionDate);
        System.out.println("Student registered successfully: " + student.getName());
        return student;
    }

    public Course createCourse(String courseId, String title, String description, int creditHours, 
                              String schedule, int capacity) {
        Course course = new Course(courseId, title, description, creditHours, schedule, capacity);
        System.out.println("Course created successfully: " + course.getTitle());
        return course;
    }

    public void assignFacultyToCourse(Faculty faculty, Course course) {
        faculty.assignCourse(course);
    }

    @Override
    public void displayMenu() {
        System.out.println("\n--- Admin Staff Menu ---");
        System.out.println("1. Register New Student");
        System.out.println("2. Create New Course");
        System.out.println("3. Assign Faculty to Course");
        System.out.println("4. Update Profile");
        System.out.println("5. Logout");
    }

    @Override
    public String toString() {
        return "Staff ID: " + staffId + ", Name: " + getName() + ", Role: " + role;
    }
}

class SystemAdmin extends User {
    private String adminId;
    private int securityLevel;

    public SystemAdmin(String userId, String username, String password, String name, String email, 
                      String contactInfo, String adminId, int securityLevel) {
        super(userId, username, password, name, email, contactInfo);
        this.adminId = adminId;
        this.securityLevel = securityLevel;
    }

    public String getAdminId() { return adminId; }
    public void setAdminId(String adminId) { this.adminId = adminId; }

    public int getSecurityLevel() { return securityLevel; }
    public void setSecurityLevel(int securityLevel) { this.securityLevel = securityLevel; }

    public User createUser(String userType, String userId, String username, String password, 
                         String name, String email, String contactInfo) {
        User newUser = null;
        
        if (password.length() < 6) {
            System.out.println("Password must be at least 6 characters long.");
            return null;
        }
        
        switch(userType.toLowerCase()) {
            case "student":
                newUser = new Student(userId, username, password, name, email, contactInfo, "S" + userId, "2023-01-01");
                break;
            case "faculty":
                newUser = new Faculty(userId, username, password, name, email, contactInfo, "F" + userId, "General", "General");
                break;
            case "admin":
                newUser = new AdminStaff(userId, username, password, name, email, contactInfo, "A" + userId, "Administration", "General");
                break;
            case "sysadmin":
                newUser = new SystemAdmin(userId, username, password, name, email, contactInfo, "SA" + userId, 1);
                break;
            default:
                System.out.println("Invalid user type.");
                return null;
        }
        
        System.out.println("User created successfully: " + newUser.getName() + " (" + userType + ")");
        return newUser;
    }

    public void backupData() {
        System.out.println("System data backup initiated...");
        System.out.println("Data backup completed successfully.");
    }

    @Override
    public void displayMenu() {
        System.out.println("\n--- System Administrator Menu ---");
        System.out.println("1. Create New User");
        System.out.println("2. Backup System Data");
        System.out.println("3. Update Profile");
        System.out.println("4. Logout");
    }

    @Override
    public String toString() {
        return "Admin ID: " + adminId + ", Name: " + getName() + ", Security Level: " + securityLevel;
    }
}

class Course {
    private String courseId;
    private String title;
    private String description;
    private int creditHours;
    private String schedule;
    private Faculty instructor;
    private Student[] enrolledStudents;
    private String[] studentGrades;
    private int capacity;
    private int enrollmentCount;

    public Course(String courseId, String title, String description, int creditHours, String schedule, int capacity) {
        this.courseId = courseId;
        this.title = title;
        this.description = description;
        this.creditHours = creditHours;
        this.schedule = schedule;
        this.capacity = capacity;
        this.enrolledStudents = new Student[capacity];
        this.studentGrades = new String[capacity];
        this.enrollmentCount = 0;
    }

    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getCreditHours() { return creditHours; }
    public void setCreditHours(int creditHours) { this.creditHours = creditHours; }

    public String getSchedule() { return schedule; }
    public void setSchedule(String schedule) { this.schedule = schedule; }

    public Faculty getInstructor() { return instructor; }
    public void setInstructor(Faculty instructor) { this.instructor = instructor; }

    public int getCapacity() { return capacity; }
    public int getEnrollmentCount() { return enrollmentCount; }
    public int getAvailableSeats() { return capacity - enrollmentCount; }
    
    public Student[] getEnrolledStudents() {
        Student[] students = new Student[enrollmentCount];
        System.arraycopy(enrolledStudents, 0, students, 0, enrollmentCount);
        return students;
    }

    public boolean addStudent(Student student) {
        if (enrollmentCount < capacity) {
            for (int i = 0; i < enrollmentCount; i++) {
                if (enrolledStudents[i].getStudentId().equals(student.getStudentId())) {
                    System.out.println("Student already enrolled in this course.");
                    return false;
                }
            }
            
            enrolledStudents[enrollmentCount] = student;
            studentGrades[enrollmentCount] = "N/A";
            enrollmentCount++;
            return true;
        } else {
            System.out.println("Course is full.");
            return false;
        }
    }

    public boolean removeStudent(Student student) {
        for (int i = 0; i < enrollmentCount; i++) {
            if (enrolledStudents[i].getStudentId().equals(student.getStudentId())) {
                for (int j = i; j < enrollmentCount - 1; j++) {
                    enrolledStudents[j] = enrolledStudents[j + 1];
                    studentGrades[j] = studentGrades[j + 1];
                }
                enrolledStudents[enrollmentCount - 1] = null;
                studentGrades[enrollmentCount - 1] = null;
                enrollmentCount--;
                return true;
            }
        }
        return false;
    }

    public void assignGrade(Student student, String grade) {
        for (int i = 0; i < enrollmentCount; i++) {
            if (enrolledStudents[i].getStudentId().equals(student.getStudentId())) {
                studentGrades[i] = grade;
                return;
            }
        }
        System.out.println("Student not found in this course.");
    }

    public String getGradeForStudent(Student student) {
        for (int i = 0; i < enrollmentCount; i++) {
            if (enrolledStudents[i].getStudentId().equals(student.getStudentId())) {
                return studentGrades[i];
            }
        }
        return "Not enrolled";
    }

    public void displayEnrolledStudents() {
        if (enrollmentCount == 0) {
            System.out.println("No students enrolled in this course.");
            return;
        }
        
        System.out.println("\n--- Students enrolled in " + title + " ---");
        System.out.println("Student ID\tName\t\tGrade");
        System.out.println("------------------------------------------");
        for (int i = 0; i < enrollmentCount; i++) {
            System.out.println(enrolledStudents[i].getStudentId() + "\t" + 
                           enrolledStudents[i].getName() + "\t\t" + 
                           studentGrades[i]);
        }
    }

    @Override
    public String toString() {
        return "Course ID: " + courseId + ", Title: " + title + ", Credits: " + creditHours + 
               ", Available Seats: " + getAvailableSeats() + "/" + capacity;
    }
}

class Department {
    private String departmentId;
    private String name;
    private Faculty[] faculty;
    private Course[] offeredCourses;
    private int facultyCount;
    private int courseCount;

    public Department(String departmentId, String name) {
        this.departmentId = departmentId;
        this.name = name;
        this.faculty = new Faculty[20];
        this.offeredCourses = new Course[50];
        this.facultyCount = 0;
        this.courseCount = 0;
    }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public boolean addFaculty(Faculty faculty) {
        if (facultyCount < this.faculty.length) {
            for (int i = 0; i < facultyCount; i++) {
                if (this.faculty[i].getFacultyId().equals(faculty.getFacultyId())) {
                    System.out.println("Faculty already in this department.");
                    return false;
                }
            }
            
            this.faculty[facultyCount] = faculty;
            facultyCount++;
            System.out.println(faculty.getName() + " added to " + name + " department.");
            return true;
        } else {
            System.out.println("Cannot add more faculty. Maximum limit reached.");
            return false;
        }
    }

    public boolean removeFaculty(Faculty faculty) {
        for (int i = 0; i < facultyCount; i++) {
            if (this.faculty[i].getFacultyId().equals(faculty.getFacultyId())) {
                for (int j = i; j < facultyCount - 1; j++) {
                    this.faculty[j] = this.faculty[j + 1];
                }
                this.faculty[facultyCount - 1] = null;
                facultyCount--;
                System.out.println(faculty.getName() + " removed from " + name + " department.");
                return true;
            }
        }
        System.out.println("Faculty not found in this department.");
        return false;
    }

    public boolean addCourse(Course course) {
        if (courseCount < offeredCourses.length) {
            for (int i = 0; i < courseCount; i++) {
                if (offeredCourses[i].getCourseId().equals(course.getCourseId())) {
                    System.out.println("Course already offered by this department.");
                    return false;
                }
            }
            
            offeredCourses[courseCount] = course;
            courseCount++;
            System.out.println(course.getTitle() + " added to " + name + " department.");
            return true;
        } else {
            System.out.println("Cannot add more courses. Maximum limit reached.");
            return false;
        }
    }

    public void displayFacultyList() {
        if (facultyCount == 0) {
            System.out.println("No faculty in this department.");
            return;
        }
        
        System.out.println("\n--- Faculty in " + name + " Department ---");
        for (int i = 0; i < facultyCount; i++) {
            System.out.println((i + 1) + ". " + faculty[i].getName() + " (ID: " + faculty[i].getFacultyId() + ")");
        }
    }

    public void displayCourseList() {
        if (courseCount == 0) {
            System.out.println("No courses offered by this department.");
            return;
        }
        
        System.out.println("\n--- Courses offered by " + name + " Department ---");
        for (int i = 0; i < courseCount; i++) {
            System.out.println((i + 1) + ". " + offeredCourses[i].getTitle() + " (ID: " + offeredCourses[i].getCourseId() + ")");
        }
    }

    @Override
    public String toString() {
        return "Department: " + name + " (ID: " + departmentId + "), Faculty: " + facultyCount + ", Courses: " + courseCount;
    }
}

class University {
    private String name;
    private Department[] departments;
    private User[] users;
    private Course[] courses;
    private int departmentCount;
    private int userCount;
    private int courseCount;

    public void setName(String name) {
        this.name = name;
    }

    public void setDepartments(Department[] departments) {
        this.departments = departments;
    }

    public void setUsers(User[] users) {
        this.users = users;
    }

    public void setCourses(Course[] courses) {
        this.courses = courses;
    }

    public void setDepartmentCount(int departmentCount) {
        this.departmentCount = departmentCount;
    }

    public void setUserCount(int userCount) {
        this.userCount = userCount;
    }

    public void setCourseCount(int courseCount) {
        this.courseCount = courseCount;
    }

    public String getName() {
        return name;
    }

    public Department[] getDepartments() {
        return departments;
    }

    public User[] getUsers() {
        return users;
    }

    public Course[] getCourses() {
        return courses;
    }

    public int getDepartmentCount() {
        return departmentCount;
    }

    public int getUserCount() {
        return userCount;
    }

    public int getCourseCount() {
        return courseCount;
    }

    public University(String name) {
        this.name = name;
        this.departments = new Department[10];
        this.users = new User[100];
        this.courses = new Course[100];
        this.departmentCount = 0;
        this.userCount = 0;
        this.courseCount = 0;
        System.out.println(name + " University Management System initialized.");
    }

    public void addDepartment(Department department) {
        if (departmentCount < departments.length) {
            departments[departmentCount] = department;
            departmentCount++;
            System.out.println(department.getName() + " department added successfully.");
        } else {
            System.out.println("Cannot add more departments. Maximum limit reached.");
        }
    }

    public void addUser(User user) {
        if (userCount < users.length) {
            users[userCount] = user;
            userCount++;
        } else {
            System.out.println("Cannot add more users. Maximum limit reached.");
        }
    }

    public void addCourse(Course course) {
        if (courseCount < courses.length) {
            courses[courseCount] = course;
            courseCount++;
            System.out.println(course.getTitle() + " course added successfully.");
        } else {
            System.out.println("Cannot add more courses. Maximum limit reached.");
        }
    }

    public User login(String username, String password) {
        for (int i = 0; i < userCount; i++) {
            if (users[i].getUsername().equals(username) && users[i].getPassword().equals(password)) {
                System.out.println("Login successful. Welcome, " + users[i].getName() + "!");
                return users[i];
            }
        }
        System.out.println("Invalid username or password.");
        return null;
    }

    public void saveAllData() {
        List<User> userList = new ArrayList<>();
        for (int i = 0; i < userCount; i++) {
            userList.add(users[i]);
        }
        
        List<Course> courseList = new ArrayList<>();
        for (int i = 0; i < courseCount; i++) {
            courseList.add(courses[i]);
        }
        
        FileManager.saveUsers(userList);
        FileManager.saveCourses(courseList);
        FileManager.saveEnrollments(courseList);
    }
    
    public void loadAllData() {
        List<User> loadedUsers = FileManager.loadUsers();
        userCount = 0;
        for (User user : loadedUsers) {
            if (userCount < users.length) {
                users[userCount++] = user;
            }
        }
        
        List<Course> loadedCourses = FileManager.loadCourses();
        courseCount = 0;
        for (Course course : loadedCourses) {
            if (courseCount < courses.length) {
                courses[courseCount++] = course;
            }
        }
        
        List<Student> students = new ArrayList<>();
        for (User user : loadedUsers) {
            if (user instanceof Student) {
                students.add((Student)user);
            }
        }
        FileManager.loadEnrollments(loadedCourses, students);
    }
}

class FileManager {
    private static final String USERS_FILE = "D:\\SEMS2\\PROG2\\PROJ PROG\\users.txt";
private static final String COURSES_FILE = "D:\\SEMS2\\PROG2\\PROJ PROG\\courses.txt";
private static final String ENROLLMENTS_FILE = "D:\\SEMS2\\PROG2\\PROJ PROG\\enrollments.txt";
    
    public static void saveUsers(List<User> users) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User user : users) {
                String userType = user instanceof Student ? "Student" :
                                user instanceof Faculty ? "Faculty" :
                                user instanceof AdminStaff ? "AdminStaff" :
                                user instanceof SystemAdmin ? "SystemAdmin" : "User";
                
                writer.println(userType + "," + 
                    user.getUserId() + "," + 
                    user.getUsername() + "," + 
                    user.getPassword() + "," + 
                    user.getName() + "," + 
                    user.getEmail() + "," + 
                    user.getContactInfo());
            }
            System.out.println("Users saved successfully to " + USERS_FILE);
        } catch (IOException e) {
            System.err.println("Error saving users: " + e.getMessage());
        }
    }
    
    public static List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 7) continue;
                
                String userType = parts[0];
                String userId = parts[1];
                String username = parts[2];
                String password = parts[3];
                String name = parts[4];
                String email = parts[5];
                String contactInfo = parts[6];
                
                User user = null;
                switch (userType) {
                    case "Student":
                        user = new Student(userId, username, password, name, email, contactInfo, 
                                           "S" + userId, "2023-01-01");
                        break;
                    case "Faculty":
                        user = new Faculty(userId, username, password, name, email, contactInfo, 
                                          "F" + userId, "General", "General");
                        break;
                    case "AdminStaff":
                        user = new AdminStaff(userId, username, password, name, email, contactInfo, 
                                           "A" + userId, "Administration", "General");
                        break;
                    case "SystemAdmin":
                        user = new SystemAdmin(userId, username, password, name, email, contactInfo, 
                                             "SA" + userId, 1);
                        break;
                    default:
                        user = new Student(userId, username, password, name, email, contactInfo, 
                                         "S" + userId, "2023-01-01");
                }
                users.add(user);
            }
            System.out.println("Users loaded successfully from " + USERS_FILE);
        } catch (IOException e) {
            System.err.println("Error loading users: " + e.getMessage());
        }
        return users;
    }
    
    public static void saveCourses(List<Course> courses) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(COURSES_FILE))) {
            for (Course course : courses) {
                writer.println(course.getCourseId() + "," + 
                    course.getTitle() + "," + 
                    course.getDescription().replace(",", ";") + "," + 
                    course.getCreditHours() + "," + 
                    course.getSchedule() + "," + 
                    course.getCapacity());
            }
            System.out.println("Courses saved successfully to " + COURSES_FILE);
        } catch (IOException e) {
            System.err.println("Error saving courses: " + e.getMessage());
        }
    }
    
    public static List<Course> loadCourses() {
        List<Course> courses = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(COURSES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 6) continue;
                
                Course course = new Course(
                    parts[0], // courseId
                    parts[1], // title
                    parts[2].replace(";", ","), // description
                    Integer.parseInt(parts[3]), // creditHours
                    parts[4], // schedule
                    Integer.parseInt(parts[5])  // capacity
                );
                courses.add(course);
            }
            System.out.println("Courses loaded successfully from " + COURSES_FILE);
        } catch (IOException e) {
            System.err.println("Error loading courses: " + e.getMessage());
        }
        return courses;
    }
    
    public static void saveEnrollments(List<Course> courses) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ENROLLMENTS_FILE))) {
            for (Course course : courses) {
                Student[] students = course.getEnrolledStudents();
                for (int i = 0; i < course.getEnrollmentCount(); i++) {
                    Student student = students[i];
                    String grade = course.getGradeForStudent(student);
                    
                    writer.println(course.getCourseId() + "," + 
                        student.getStudentId() + "," + 
                        grade);
                }
            }
            System.out.println("Enrollments saved successfully to " + ENROLLMENTS_FILE);
        } catch (IOException e) {
            System.err.println("Error saving enrollments: " + e.getMessage());
        }
    }
    
    public static void loadEnrollments(List<Course> courses, List<Student> students) {
        try (BufferedReader reader = new BufferedReader(new FileReader(ENROLLMENTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 3) continue;
                
                String courseId = parts[0];
                String studentId = parts[1];
                String grade = parts[2];
                
                Course course = findCourseById(courses, courseId);
                Student student = findStudentById(students, studentId);
                
                if (course != null && student != null) {
                    course.addStudent(student);
                    course.assignGrade(student, grade);
                }
            }
            System.out.println("Enrollments loaded successfully from " + ENROLLMENTS_FILE);
        } catch (IOException e) {
            System.err.println("Error loading enrollments: " + e.getMessage());
        }
    }
    
    private static Course findCourseById(List<Course> courses, String courseId) {
        for (Course course : courses) {
            if (course.getCourseId().equals(courseId)) {
                return course;
            }
        }
        return null;
    }
    
    private static Student findStudentById(List<Student> students, String studentId) {
        for (Student student : students) {
            if (student.getStudentId().equals(studentId)) {
                return student;
            }
        }
        return null;
    }
}