package com.HireSmart.backend.common.exception;

import com.HireSmart.backend.identity.exception.UserAlreadyExistsException;
import com.HireSmart.backend.identity.exception.UserNotFoundException;
import com.HireSmart.backend.requisition.exception.DuplicateResourceException;
import com.HireSmart.backend.requisition.exception.InvalidJobStateException;
import com.HireSmart.backend.requisition.exception.JobNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleAlreadyExists() {
        ResponseEntity<Map<String, String>> response =
                handler.handleAlreadyExists(new UserAlreadyExistsException("user@test.com"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("USER_ALREADY_EXISTS", response.getBody().get("error"));
    }

    @Test
    void handleUserNotFound() {
        ResponseEntity<Map<String, String>> response =
                handler.handleUserNotFound(new UserNotFoundException("User not found"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("USER_NOT_FOUND", response.getBody().get("error"));
    }

    @Test
    void handleBadCredentials() {
        ResponseEntity<Map<String, String>> response =
                handler.handleBadCredentials(new BadCredentialsException("bad"));
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("INVALID_CREDENTIALS", response.getBody().get("error"));
    }

    @Test
    void handleJobNotFound() {
        ResponseEntity<Map<String, String>> response =
                handler.handleJobNotFound(new JobNotFoundException("Job not found"));
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("JOB_NOT_FOUND", response.getBody().get("error"));
    }

    @Test
    void handleInvalidJobState() {
        ResponseEntity<Map<String, String>> response =
                handler.handleInvalidJobState(new InvalidJobStateException("Invalid state"));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("INVALID_JOB_STATE", response.getBody().get("error"));
    }

    @Test
    void handleDuplicateResource() {
        ResponseEntity<Map<String, String>> response =
                handler.handleDuplicateResource(new DuplicateResourceException("Duplicate"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("DUPLICATE_RESOURCE", response.getBody().get("error"));
    }
}
