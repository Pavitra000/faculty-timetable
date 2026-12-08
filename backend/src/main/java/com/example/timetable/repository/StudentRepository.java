package com.example.timetable.repository;

import com.example.timetable.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Integer> {

    @Query("select s from Course c join c.students s where c.courseId = :courseId order by s.rollNumber")
    List<Student> findByCourseId(@Param("courseId") Integer courseId);
}
