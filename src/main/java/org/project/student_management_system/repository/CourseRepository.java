package org.project.student_management_system.repository;

import org.project.student_management_system.entity.Course;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CourseRepository extends JpaRepository<Course, Long> {

    @EntityGraph(attributePaths = "students")
    @Query("select c from Course c where c.id = :id")
    Optional<Course> findByIdWithStudents(@Param("id") Long id);

    // 集合保持 LAZY，由 Course.students 上的 @BatchSize 批量加载。
    @Query("select c from Course c order by c.id")
    List<Course> findAllForBatchFetching();
}