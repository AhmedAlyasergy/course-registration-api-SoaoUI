package edu.swtesting.registration.service;

/** Thrown when a business rule rejects a request. Carries the HTTP status to return. */
public class RegistrationException extends RuntimeException {

    private final int httpStatus;
    private final String errorCode;
    private final String field;

    public RegistrationException(int httpStatus, String errorCode, String field, String message) {
        super(message);
        this.httpStatus = httpStatus;
        this.errorCode = errorCode;
        this.field = field;
    }

    public int getHttpStatus() { return httpStatus; }
    public String getErrorCode() { return errorCode; }
    public String getField() { return field; }
}
