package edu.swtesting.registration.service;

import edu.swtesting.registration.model.Course;
import edu.swtesting.registration.model.Registration;
import edu.swtesting.registration.model.RegistrationRequest;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * All business rules of the Course Registration system.
 * Data is kept in memory, so restarting the app (or calling POST /api/test/reset)
 * gives every test run the same starting state.
 *
 * Rules are checked in this order; the first broken rule is returned:
 *   1. studentId          exactly 9 digits                        -> 400 INVALID_STUDENT_ID
 *   2. studentName        3 to 50 characters                      -> 400 INVALID_NAME
 *   3. gpa                0.00 to 4.00                            -> 400 INVALID_GPA
 *   4. currentCreditHours 0 to 21                                 -> 400 INVALID_CREDIT_HOURS
 *   5. courseCode         2-4 capital letters + 3 digits          -> 400 INVALID_COURSE_CODE
 *   6. course exists in the catalog                               -> 404 COURSE_NOT_FOUND
 *   7. student not already registered in this course              -> 409 DUPLICATE_REGISTRATION
 *   8. course has a free seat                                     -> 409 COURSE_FULL
 *   9. current + course hours within the GPA credit limit         -> 422 CREDIT_LIMIT_EXCEEDED
 *
 * GPA credit limit (decision table):
 *   GPA <  2.00         -> max 12 credit hours (academic probation)
 *   2.00 <= GPA < 3.00  -> max 18 credit hours (normal load)
 *   GPA >= 3.00         -> max 21 credit hours (honour load)
 */
@Service
public class RegistrationService {

    public static final int PROBATION_LIMIT = 12;
    public static final int NORMAL_LIMIT = 18;
    public static final int HONOUR_LIMIT = 21;

    private static final Pattern STUDENT_ID = Pattern.compile("\\d{9}");
    private static final Pattern COURSE_CODE = Pattern.compile("[A-Z]{2,4}\\d{3}");

    private final Map<String, Course> catalog = new LinkedHashMap<>();
    private final Map<String, Registration> registrations = new LinkedHashMap<>();
    private int nextId = 1001;

    public RegistrationService() {
        addCourse(new Course("CS101", "Introduction to Programming", 3, 30));
        addCourse(new Course("CS201", "Data Structures", 3, 30));
        addCourse(new Course("SE301", "Software Engineering", 3, 25));
        addCourse(new Course("MATH201", "Linear Algebra", 4, 40));
        addCourse(new Course("PRJ499", "Graduation Project", 6, 10));
        addCourse(new Course("SWT401", "Software Testing", 3, 2)); // only 2 seats: use it to test COURSE_FULL
    }

    private void addCourse(Course course) {
        catalog.put(course.getCode(), course);
    }

    // ---------------------------------------------------------------- queries

    public synchronized Collection<Course> getCourses() {
        return catalog.values();
    }

    public synchronized Course getCourse(String code) {
        Course course = catalog.get(code);
        if (course == null) {
            throw new RegistrationException(404, "COURSE_NOT_FOUND", "courseCode",
                    "No course with code '" + code + "'");
        }
        return course;
    }

    public synchronized List<Registration> getRegistrations() {
        return new ArrayList<>(registrations.values());
    }

    public synchronized Registration getRegistration(String id) {
        Registration registration = registrations.get(id);
        if (registration == null) {
            throw new RegistrationException(404, "REGISTRATION_NOT_FOUND", "registrationId",
                    "No registration with id '" + id + "'");
        }
        return registration;
    }

    // --------------------------------------------------------------- commands

    public synchronized Registration register(RegistrationRequest request) {
        validateFields(request);

        Course course = getCourse(request.courseCode());

        boolean alreadyRegistered = registrations.values().stream().anyMatch(r ->
                r.getStatus() == Registration.Status.APPROVED
                        && r.getStudentId().equals(request.studentId())
                        && r.getCourseCode().equals(course.getCode()));
        if (alreadyRegistered) {
            throw new RegistrationException(409, "DUPLICATE_REGISTRATION", "courseCode",
                    "Student " + request.studentId() + " is already registered in " + course.getCode());
        }

        if (course.isFull()) {
            throw new RegistrationException(409, "COURSE_FULL", "courseCode",
                    course.getCode() + " has no free seats (capacity " + course.getCapacity() + ")");
        }

        int maxHours = maxCreditHours(request.gpa());
        int totalHours = request.currentCreditHours() + course.getCreditHours();
        if (totalHours > maxHours) {
            throw new RegistrationException(422, "CREDIT_LIMIT_EXCEEDED", "currentCreditHours",
                    "Total " + totalHours + " credit hours exceeds the limit of " + maxHours
                            + " for GPA " + request.gpa());
        }

        course.takeSeat();
        String id = "REG-" + nextId++;
        Registration registration = new Registration(id, request.studentId(), request.studentName().trim(),
                course.getCode(), totalHours, maxHours);
        registrations.put(id, registration);
        return registration;
    }

    public synchronized Registration drop(String id) {
        Registration registration = getRegistration(id);
        if (registration.getStatus() == Registration.Status.DROPPED) {
            throw new RegistrationException(409, "ALREADY_DROPPED", "registrationId",
                    "Registration " + id + " was already dropped");
        }
        registration.drop();
        catalog.get(registration.getCourseCode()).freeSeat();
        return registration;
    }

    /** Puts the system back in its starting state. Called from SoapUI before a test run. */
    public synchronized void reset() {
        registrations.clear();
        catalog.values().forEach(Course::resetSeats);
        nextId = 1001;
    }

    // ------------------------------------------------------------ rule logic

    /** Credit-hour limit for a GPA (see the decision table at the top of this class). */
    public int maxCreditHours(double gpa) {
        if (gpa < 2.0) {
            return PROBATION_LIMIT;
        }
        if (gpa >= 3.0)  {          // DEMO DEFECT: should be gpa >= 3.0 (see README, "Planted defect")
            return HONOUR_LIMIT;
        }
        return NORMAL_LIMIT;
    }

    private void validateFields(RegistrationRequest r) {
        if (r.studentId() == null || !STUDENT_ID.matcher(r.studentId()).matches()) {
            throw new RegistrationException(400, "INVALID_STUDENT_ID", "studentId",
                    "studentId must be exactly 9 digits");
        }
        String name = r.studentName() == null ? "" : r.studentName().trim();
        if (name.length() < 3 || name.length() > 50) {
            throw new RegistrationException(400, "INVALID_NAME", "studentName",
                    "studentName must be 3 to 50 characters");
        }
        if (r.gpa() == null || r.gpa() < 0.0 || r.gpa() > 4.0) {
            throw new RegistrationException(400, "INVALID_GPA", "gpa",
                    "gpa must be between 0.00 and 4.00");
        }
        if (r.currentCreditHours() == null || r.currentCreditHours() < 0 || r.currentCreditHours() > HONOUR_LIMIT) {
            throw new RegistrationException(400, "INVALID_CREDIT_HOURS", "currentCreditHours",
                    "currentCreditHours must be between 0 and " + HONOUR_LIMIT);
        }
        if (r.courseCode() == null || !COURSE_CODE.matcher(r.courseCode()).matches()) {
            throw new RegistrationException(400, "INVALID_COURSE_CODE", "courseCode",
                    "courseCode must be 2-4 capital letters followed by 3 digits, e.g. CS101");
        }
    }
}
