package edu.swtesting.registration.model;

/**
 * JSON body of POST /api/registrations.
 * Fields are wrapper types (Double, Integer) so a missing field arrives as null
 * and can be reported as a validation error instead of silently becoming 0.
 */
public record RegistrationRequest(
        String studentId,
        String studentName,
        Double gpa,
        Integer currentCreditHours,
        String courseCode) {
}
