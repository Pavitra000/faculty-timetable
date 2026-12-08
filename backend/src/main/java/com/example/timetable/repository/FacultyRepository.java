package com.example.timetable.repository;

import com.example.timetable.entity.Faculty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FacultyRepository extends JpaRepository<Faculty, Integer> {

    @Query("select f from Faculty f join f.user u where lower(u.email) = lower(:email)")
    Optional<Faculty> findByUserEmail(@Param("email") String email);
}
