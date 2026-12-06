package org.project.student_management_system.repository;

import jakarta.persistence.EntityManager;
import org.hibernate.Hibernate;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.project.student_management_system.entity.Course;
import org.project.student_management_system.entity.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DataJpaTest
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:student-course-test;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.properties.hibernate.generate_statistics=true"
})
class StudentCourseRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void entityGraphsLoadTheManyToManyRelationshipFromBothSides() {
        Course course = new Course();
        course.setCourseCode("CS101");
        course.setName("Computer Science");
        course = courseRepository.saveAndFlush(course);

        Student student = new Student(null, "San", "Zhang", "san@example.com", "CS");
        student.getCourses().add(course);
        student = studentRepository.saveAndFlush(student);
        Long studentId = student.getId();
        Long courseId = course.getId();
        entityManager.clear();

        Student studentWithLazyCourses = studentRepository.findById(studentId).orElseThrow();
        assertFalse(Hibernate.isInitialized(studentWithLazyCourses.getCourses()));

        entityManager.clear();
        Student studentWithCourses = studentRepository.findByIdWithCourses(studentId).orElseThrow();
        assertTrue(Hibernate.isInitialized(studentWithCourses.getCourses()));
        assertEquals(List.of(courseId), studentWithCourses.getCourses().stream()
                .map(Course::getId)
                .toList());

        entityManager.clear();
        Course courseWithLazyStudents = courseRepository.findById(courseId).orElseThrow();
        assertFalse(Hibernate.isInitialized(courseWithLazyStudents.getStudents()));

        entityManager.clear();
        Course courseWithStudents = courseRepository.findByIdWithStudents(courseId).orElseThrow();
        assertTrue(Hibernate.isInitialized(courseWithStudents.getStudents()));
        assertEquals(List.of(studentId), courseWithStudents.getStudents().stream()
                .map(Student::getId)
                .toList());
    }

    @Test
    void joinFetchAndEntityGraphLoadAllStudentCourses() {
        Course course = new Course();
        course.setCourseCode("CS201");
        course.setName("Databases");
        course = courseRepository.saveAndFlush(course);

        Student student = new Student(null, "Lin", "Li", "lin@example.com", "CS");
        student.getCourses().add(course);
        studentRepository.saveAndFlush(student);
        entityManager.clear();

        List<Student> studentsWithJoinFetch = studentRepository.findAllWithCoursesUsingJoinFetch();
        assertTrue(Hibernate.isInitialized(studentsWithJoinFetch.get(0).getCourses()));
        assertEquals(1, studentsWithJoinFetch.get(0).getCourses().size());

        entityManager.clear();
        List<Student> studentsWithEntityGraph = studentRepository.findAllWithCoursesUsingEntityGraph();
        assertTrue(Hibernate.isInitialized(studentsWithEntityGraph.get(0).getCourses()));
        assertEquals(1, studentsWithEntityGraph.get(0).getCourses().size());
    }

    @Test
    void dtoProjectionReturnsOnlyStudentAndCourseColumns() {
        Course course = new Course();
        course.setCourseCode("CS301");
        course.setName("Algorithms");
        course = courseRepository.saveAndFlush(course);

        Student enrolledStudent = new Student(null, "Mei", "Wu", "mei@example.com", "CS");
        enrolledStudent.getCourses().add(course);
        studentRepository.saveAndFlush(enrolledStudent);
        studentRepository.saveAndFlush(new Student(null, "Bo", "He", "bo@example.com", "Math"));
        entityManager.clear();

        var projections = studentRepository.findStudentCourseProjections();

        assertEquals(2, projections.size());
        assertEquals("Algorithms", projections.get(0).courseName());
        assertEquals("CS", projections.get(0).major());
        assertEquals(null, projections.get(1).courseId());
    }

    @Test
    void nPlusOneExampleExecutesOneQueryPerStudentCollection() {
        Course course = new Course();
        course.setCourseCode("CS401");
        course.setName("Networks");
        course = courseRepository.saveAndFlush(course);
        studentRepository.saveAllAndFlush(List.of(
                studentWithCourse("a@example.com", course),
                studentWithCourse("b@example.com", course),
                studentWithCourse("c@example.com", course)));
        entityManager.clear();

        Statistics statistics = statistics();
        statistics.clear();
        List<Student> students = studentRepository.findAll();
        students.forEach(student -> student.getCourses().size());

        assertEquals(4, statistics.getPrepareStatementCount());
    }

    @Test
    void batchFetchingLoadsMultipleCourseStudentCollectionsInOneBatch() {
        List<Course> courses = List.of(course("CS501"), course("CS502"), course("CS503"));
        courseRepository.saveAllAndFlush(courses);
        Student student = new Student(null, "Kai", "Chen", "kai@example.com", "CS");
        student.getCourses().addAll(courses);
        studentRepository.saveAndFlush(student);
        entityManager.clear();

        Statistics statistics = statistics();
        statistics.clear();
        List<Course> loadedCourses = courseRepository.findAllForBatchFetching();
        loadedCourses.forEach(course -> course.getStudents().size());

        assertEquals(2, statistics.getPrepareStatementCount());
    }

    private Statistics statistics() {
        return entityManager.getEntityManagerFactory()
                .unwrap(SessionFactory.class)
                .getStatistics();
    }

    private Student studentWithCourse(String email, Course course) {
        Student student = new Student(null, "Test", "Student", email, "CS");
        student.getCourses().add(course);
        return student;
    }

    private Course course(String code) {
        Course course = new Course();
        course.setCourseCode(code);
        course.setName("Course " + code);
        return course;
    }
}