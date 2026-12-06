package org.project.student_management_system.service;

import org.project.student_management_system.dto.StudentDto;
import org.project.student_management_system.dto.CourseDto;
import org.project.student_management_system.dto.StudentCourseProjectionDto;
import org.project.student_management_system.dto.StudentCoursesDto;
import org.project.student_management_system.entity.Course;
import org.project.student_management_system.entity.Student;
import org.project.student_management_system.exception.CourseNotFoundException;
import org.project.student_management_system.exception.StudentNotFoundException;
import org.project.student_management_system.mapper.CourseMapper;
import org.project.student_management_system.mapper.StudentMapper;
import org.project.student_management_system.repository.CourseRepository;
import org.project.student_management_system.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/*
 * 事务说明:
 * isolation（隔离级别）—— 控制并发事务之间能"看到"彼此多少未提交/已提交的数据
 *   - DEFAULT          : 使用数据库默认级别（MySQL InnoDB 默认是 REPEATABLE_READ）
 *   - READ_UNCOMMITTED : 可读到别人未提交的数据（脏读）
 *   - READ_COMMITTED   : 只能读到已提交的数据，避免脏读
 *   - REPEATABLE_READ  : 同一事务内多次读取同一行结果一致，避免不可重复读
 *   - SERIALIZABLE     : 完全串行化，最安全但并发性能最差
 *
 * propagation（传播行为）—— 当一个事务方法被另一个方法调用时，事务如何"传递"
 *   - REQUIRED     : 有事务就加入，没有就新建（默认，最常用）
 *   - REQUIRES_NEW : 总是新建事务，挂起外层事务
 *   - SUPPORTS     : 有事务就加入，没有就以非事务方式执行
 *   - MANDATORY    : 必须在已有事务中调用，否则抛异常
 *   - NOT_SUPPORTED: 以非事务方式执行，挂起外层事务
 *   - NEVER        : 不能在事务中调用，否则抛异常
 *   - NESTED       : 在外层事务中创建保存点（savepoint），可单独回滚

 */
@Service
public class StudentService {

    private final StudentRepository sr;
    private final CourseRepository cr;

    public StudentService(StudentRepository sr, CourseRepository cr) {
        this.sr = sr;
        this.cr = cr;
    }

    // 写操作：加入或新建事务；READ_COMMITTED 保证不会基于其他事务未提交的数据写入
    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED)
    public StudentDto createStudent(StudentDto studentDto) {
        Student student = StudentMapper.mapToStudent(studentDto);
        Student savedStudent = sr.save(student);
        return StudentMapper.mapToStudentDto(savedStudent);
    }

    // 读操作：readOnly = true 让 Hibernate 跳过脏检查（dirty checking），提升查询性能
    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<StudentDto> getAllStudents() {
        List<Student> students = sr.findAll();
        return students.stream()
                .map(StudentMapper::mapToStudentDto)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public StudentDto getStudentById(Long id) {
        Student student = sr.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(id));
        return StudentMapper.mapToStudentDto(student);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public StudentDto updateStudent(Long id, StudentDto updatedStudentDto) {
        Student student = sr.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(id));

        student.setFirstName(updatedStudentDto.getFirstName());
        student.setLastName(updatedStudentDto.getLastName());
        student.setEmail(updatedStudentDto.getEmail());
        student.setMajor(updatedStudentDto.getMajor());
        Student savedStudent = sr.save(student);
        return StudentMapper.mapToStudentDto(savedStudent);
    }

    @Transactional(isolation = Isolation.REPEATABLE_READ, propagation = Propagation.REQUIRED)
    public void deleteStudent(Long id) {
        Student existingStudent = sr.findById(id)
                .orElseThrow(() ->
                        new StudentNotFoundException(id));
        sr.delete(existingStudent);
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<CourseDto> getCoursesByStudentId(Long studentId) {
        Student student = sr.findByIdWithCourses(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        return student.getCourses().stream()
                .map(CourseMapper::mapToCourseDto)
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<StudentCoursesDto> getStudentsWithCoursesUsingJoinFetch() {
        return mapStudentsWithCourses(sr.findAllWithCoursesUsingJoinFetch());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<StudentCoursesDto> getStudentsWithCoursesUsingEntityGraph() {
        return mapStudentsWithCourses(sr.findAllWithCoursesUsingEntityGraph());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<StudentCoursesDto> getStudentsWithCoursesNPlusOneExample() {
        // 教学对照：遍历每个学生的懒加载课程集合，会产生 N+1 查询。
        return mapStudentsWithCourses(sr.findAll());
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED, readOnly = true)
    public List<StudentCourseProjectionDto> getStudentCourseProjections() {
        return sr.findStudentCourseProjections();
    }

    private List<StudentCoursesDto> mapStudentsWithCourses(List<Student> students) {
        return students.stream()
                .map(student -> new StudentCoursesDto(
                        student.getId(),
                        student.getFirstName(),
                        student.getLastName(),
                        student.getEmail(),
                        student.getMajor(),
                        student.getCourses().stream()
                                .map(CourseMapper::mapToCourseDto)
                                .toList()))
                .toList();
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED)
    public void enrollStudentInCourse(Long studentId, Long courseId) {
        Student student = sr.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        Course course = cr.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));
        boolean alreadyEnrolled = student.getCourses().stream()
                .anyMatch(existingCourse -> Objects.equals(existingCourse.getId(), courseId));
        if (!alreadyEnrolled) {
            student.getCourses().add(course);
            sr.save(student);
        }
    }

    @Transactional(isolation = Isolation.READ_COMMITTED, propagation = Propagation.REQUIRED)
    public void withdrawStudentFromCourse(Long studentId, Long courseId) {
        Student student = sr.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        cr.findById(courseId)
                .orElseThrow(() -> new CourseNotFoundException(courseId));
        student.getCourses().removeIf(course -> Objects.equals(course.getId(), courseId));
        sr.save(student);
    }
}
