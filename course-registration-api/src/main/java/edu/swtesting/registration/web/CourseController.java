package edu.swtesting.registration.web;

import edu.swtesting.registration.model.Course;
import edu.swtesting.registration.service.RegistrationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collection;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    private final RegistrationService service;

    public CourseController(RegistrationService service) {
        this.service = service;
    }

    /** GET /api/courses -> the whole catalog with free seats. */
    @GetMapping
    public Collection<Course> list() {
        return service.getCourses();
    }

    /** GET /api/courses/CS101 -> one course, or 404 COURSE_NOT_FOUND. */
    @GetMapping("/{code}")
    public Course get(@PathVariable String code) {
        return service.getCourse(code);
    }
}
