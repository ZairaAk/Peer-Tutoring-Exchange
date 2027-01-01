package edu.sst.peertutoringexchange;

import edu.sst.peertutoringexchange.dto.ErrorResponse;
import edu.sst.peertutoringexchange.exception.DuplicateTutorProfileEmailException;
import edu.sst.peertutoringexchange.exception.GlobalExceptionHandler;
import edu.sst.peertutoringexchange.exception.TutorProfileNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void catchAllReturnsSafeInternalServerError() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/profiles");

        ResponseEntity<ErrorResponse> response =
                handler.catchAll(new RuntimeException("secret database detail"), request);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(500, response.getBody().status());
        assertEquals("Internal server error", response.getBody().message());
        assertEquals("/api/profiles", response.getBody().path());
        assertTrue(response.getBody().errors().isEmpty());
    }

    @Test
    void notFoundAndDuplicateKeepTheirStatus() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRequestURI("/api/profiles/999999");

        ResponseEntity<ErrorResponse> notFound = handler.handleTutorProfileNotFound(
                new TutorProfileNotFoundException("Tutor profile not found: 999999"), request);
        assertEquals(HttpStatus.NOT_FOUND, notFound.getStatusCode());
        assertNotNull(notFound.getBody());
        assertEquals(404, notFound.getBody().status());

        ResponseEntity<ErrorResponse> duplicate = handler.handleDuplicateTutorProfileEmail(
                new DuplicateTutorProfileEmailException("Email already in use: asha@example.test"), request);
        assertEquals(HttpStatus.CONFLICT, duplicate.getStatusCode());
        assertNotNull(duplicate.getBody());
        assertEquals(409, duplicate.getBody().status());
        assertTrue(duplicate.getBody().errors().isEmpty());
    }
}