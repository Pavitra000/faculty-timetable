package com.example.timetable.service;

import com.example.timetable.dto.FacultyDto;
import com.example.timetable.dto.StudentDto;
import com.example.timetable.dto.TimetableEntryDto;
import com.example.timetable.entity.Course;
import com.example.timetable.entity.Faculty;
import com.example.timetable.entity.TimetableSlot;
import com.example.timetable.exception.ResourceNotFoundException;
import com.example.timetable.repository.CourseRepository;
import com.example.timetable.repository.FacultyRepository;
import com.example.timetable.repository.StudentRepository;
import com.example.timetable.repository.TimetableSlotRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TimetableService {

    private final FacultyRepository facultyRepository;
    private final CourseRepository courseRepository;
    private final TimetableSlotRepository slotRepository;
    private final StudentRepository studentRepository;

    public TimetableService(FacultyRepository facultyRepository, CourseRepository courseRepository,
                            TimetableSlotRepository slotRepository, StudentRepository studentRepository) {
        this.facultyRepository = facultyRepository;
        this.courseRepository = courseRepository;
        this.slotRepository = slotRepository;
        this.studentRepository = studentRepository;
    }

    /** Admin only: list of all faculty. */
    public List<FacultyDto> getAllFaculty() {
        return facultyRepository.findAll().stream()
                .map(f -> new FacultyDto(f.getFacultyId(), f.getName()))
                .sorted(Comparator.comparing(FacultyDto::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    /** A faculty member can view only their own timetable; an admin can view any faculty timetable. */
    public List<TimetableEntryDto> getTimetable(Integer facultyId, String email, boolean isAdmin) {
        Faculty faculty = facultyRepository.findById(facultyId)
                .orElseThrow(() -> new ResourceNotFoundException("Faculty with id " + facultyId + " not found"));

        if (!isAdmin && (email == null || !faculty.getUser().getEmail().equalsIgnoreCase(email))) {
            throw new AccessDeniedException("You can only view your own timetable");
        }

        return slotRepository.findByFacultyId(facultyId).stream()
                .sorted(Comparator.comparing(TimetableSlot::getDayOfWeek)
                        .thenComparing(TimetableSlot::getStartTime)
                        .thenComparing(t -> t.getCourse().getCourseCode()))
                .map(t -> new TimetableEntryDto(
                        t.getSlotId(),
                        t.getCourse().getCourseId(),
                        t.getCourse().getCourseCode(),
                        t.getCourse().getCourseName(),
                        t.getCourse().getSpecialization().getName(),
                        t.getRoom().getRoomNumber(),
                        t.getDayOfWeek().name(),
                        t.getStartTime().toString(),
                        t.getEndTime().toString()))
                .toList();
    }

    /** Students enrolled in a course. Faculty can view only their own courses; an admin can view any. */
    public List<StudentDto> getStudents(Integer courseId, String email, boolean isAdmin) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course with id " + courseId + " not found"));

        if (!isAdmin && (email == null || !course.getFaculty().getUser().getEmail().equalsIgnoreCase(email))) {
            throw new AccessDeniedException("You can only view students of the courses you teach");
        }

        return studentRepository.findByCourseId(courseId).stream()
                .map(s -> new StudentDto(s.getStudentId(), s.getRollNumber(), s.getName(), s.getEmail()))
                .toList();
    }

    /** Faculty id for a logged-in faculty user (null if the user has no faculty profile). */
    public Integer findFacultyIdByEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        return facultyRepository.findByUserEmail(email.trim()).map(Faculty::getFacultyId).orElse(null);
    }
}
