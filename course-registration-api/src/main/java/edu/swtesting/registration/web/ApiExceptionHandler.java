package edu.swtesting.registration.web;

import edu.swtesting.registration.model.ApiError;
import edu.swtesting.registration.service.RegistrationException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** Turns errors into the JSON body that SoapUI assertions check. */
@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(RegistrationException.class)
    public ResponseEntity<ApiError> handleRule(RegistrationException e) {
        ApiError body = new ApiError(e.getHttpStatus(), e.getErrorCode(), e.getField(), e.getMessage());
        return ResponseEntity.status(e.getHttpStatus()).body(body);
    }

    /** Broken JSON, or a wrong type such as "gpa": "abc". */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleBadJson(HttpMessageNotReadableException e) {
        ApiError body = new ApiError(400, "INVALID_JSON", null,
                "Request body is not valid JSON or a field has the wrong type");
        return ResponseEntity.badRequest().body(body);
    }
}
