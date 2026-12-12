package edu.swtesting.registration.model;

/**
 * Body returned for every rejected request, e.g.
 * {"status":400,"error":"INVALID_GPA","field":"gpa","message":"..."}
 * The "error" code is what SoapUI assertions should check.
 */
public record ApiError(int status, String error, String field, String message) {
}
