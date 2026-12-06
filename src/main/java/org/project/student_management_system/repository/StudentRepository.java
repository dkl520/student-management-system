package org.project.student_management_system.repository;

import org.project.student_management_system.dto.StudentCourseProjectionDto;
import org.project.student_management_system.entity.Student;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;


//Spring Data JPA 最强大的特性之一（通常被称为“根据方法名推导查询”，Query Method Derivation）。
//不用写 SQL 语句，也不用写具体实现。

public interface StudentRepository extends JpaRepository<Student, Long> {

    @EntityGraph(attributePaths = "courses")
    @Query("select s from Student s where s.id = :id")
    Optional<Student> findByIdWithCourses(@Param("id") Long id);

    // JOIN FETCH 在单条查询中加载学生及课程。
    @Query("select distinct s from Student s left join fetch s.courses")
    List<Student> findAllWithCoursesUsingJoinFetch();

    // EntityGraph 声明本次查询需要提前加载的关联。
    @EntityGraph(attributePaths = "courses")
    @Query("select s from Student s")
    List<Student> findAllWithCoursesUsingEntityGraph();

    // 仅选择接口所需字段，返回每行学生与课程的扁平投影。
    @Query("select new org.project.student_management_system.dto.StudentCourseProjectionDto(" +
            "s.id, s.firstName, s.lastName, s.email, s.major, " +
            "c.id, c.courseCode, c.name) " +
            "from Student s left join s.courses c order by s.id, c.id")
    List<StudentCourseProjectionDto> findStudentCourseProjections();
}

