package com.example.timetable.repository;

import com.example.timetable.entity.TimetableSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface TimetableSlotRepository extends JpaRepository<TimetableSlot, Integer> {

    @Query("select t from TimetableSlot t " +
           "join fetch t.course c join fetch c.specialization join fetch t.room " +
           "where c.faculty.facultyId = :facultyId")
    List<TimetableSlot> findByFacultyId(@Param("facultyId") Integer facultyId);
}
