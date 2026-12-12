package edu.swtesting.registration.web;

import edu.swtesting.registration.model.Registration;
import edu.swtesting.registration.model.RegistrationRequest;
import edu.swtesting.registration.service.RegistrationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RegistrationController {

    private final RegistrationService service;

    public RegistrationController(RegistrationService service) {
        this.service = service;
    }

    /** POST /api/registrations -> 201 APPROVED, or 400 / 404 / 409 / 422 with an ApiError body. */
    @PostMapping("/registrations")
    public ResponseEntity<Registration> register(@RequestBody RegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.register(request));
    }

    /** GET /api/registrations -> every registration, including dropped ones. */
    @GetMapping("/registrations")
    public List<Registration> list() {
        return service.getRegistrations();
    }

    /** GET /api/registrations/REG-1001 -> one registration, or 404. */
    @GetMapping("/registrations/{id}")
    public Registration get(@PathVariable String id) {
        return service.getRegistration(id);
    }

    /** DELETE /api/registrations/REG-1001 -> 200 DROPPED; a second call gives 409 ALREADY_DROPPED. */
    @DeleteMapping("/registrations/{id}")
    public Registration drop(@PathVariable String id) {
        return service.drop(id);
    }

    /** POST /api/test/reset -> clears all registrations. Use it as the first step of a SoapUI TestCase. */
    @PostMapping("/test/reset")
    public Map<String, String> reset() {
        service.reset();
        return Map.of("status", "RESET");
    }
}
