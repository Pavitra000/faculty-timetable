package com.example.timetable.controller;

import com.example.timetable.dto.FacultyDto;
import com.example.timetable.dto.StudentDto;
import com.example.timetable.dto.TimetableEntryDto;
import com.example.timetable.dto.UserDto;
import com.example.timetable.service.TimetableService;
import jakarta.validation.constraints.Min;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Validated
public class TimetableController {

    private final TimetableService service;

    public TimetableController(TimetableService service) {
        this.service = service;
    }

    private boolean isAdmin(Authentication auth) {
        return auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    /** Current logged-in user (used by React after Google login). */
    @GetMapping("/me")
    public UserDto me(@AuthenticationPrincipal OidcUser principal, Authentication auth) {
        boolean admin = isAdmin(auth);
        Integer facultyId = admin ? null : service.findFacultyIdByEmail(principal.getEmail());
        return new UserDto(principal.getEmail(), principal.getFullName(), admin ? "ADMIN" : "FACULTY", facultyId);
    }

    /** ADMIN only. */
    @GetMapping("/faculty")
    public List<FacultyDto> allFaculty(Authentication auth) {
        if (!isAdmin(auth)) {
            throw new AccessDeniedException("Only admin can view the list of faculty");
        }
        return service.getAllFaculty();
    }

    @GetMapping("/faculty/{facultyId}/timetable")
    public List<TimetableEntryDto> timetable(@PathVariable @Min(1) Integer facultyId,
                                             @AuthenticationPrincipal OidcUser principal, Authentication auth) {
        return service.getTimetable(facultyId, principal.getEmail(), isAdmin(auth));
    }

    @GetMapping("/courses/{courseId}/students")
    public List<StudentDto> students(@PathVariable @Min(1) Integer courseId,
                                     @AuthenticationPrincipal OidcUser principal, Authentication auth) {
        return service.getStudents(courseId, principal.getEmail(), isAdmin(auth));
    }
}
