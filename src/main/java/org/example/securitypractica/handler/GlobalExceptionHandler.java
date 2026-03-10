package org.example.securitypractica.handler;

import lombok.extern.log4j.Log4j2;
import org.example.securitypractica.dto.ErrorResponse;
import org.example.securitypractica.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.ZonedDateTime;

@Log4j2
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(NotFoundException ex) {
        log.error(ex.getMessage());
        return new ErrorResponse(ex.getMessage(), ZonedDateTime.now());
    }

    @ExceptionHandler({InvalidPathException.class, MethodArgumentNotValidException.class, BadRequestException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleBadRequest(Exception ex) {
        log.error(ex.getMessage());
        String message = ex instanceof MethodArgumentNotValidException ? "Validation failed" : ex.getMessage();
        return new ErrorResponse(message, ZonedDateTime.now());
    }

    @ExceptionHandler(UnauthorizedException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse handleUnauthorized(UnauthorizedException ex) {
        log.error(ex.getMessage());
        return new ErrorResponse(ex.getMessage(), ZonedDateTime.now());
    }

    @ExceptionHandler(AlreadyExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleAlreadyExists(AlreadyExistsException ex) {
        log.error(ex.getMessage());
        return new ErrorResponse(ex.getMessage(), ZonedDateTime.now());
    }

    @ExceptionHandler(UsernameExistsException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleUsernameExistsException(UsernameExistsException ex) {
        log.error(ex.getMessage());
        return new ErrorResponse(ex.getMessage(), ZonedDateTime.now());
    }

    @ExceptionHandler(BadCredentialsException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ErrorResponse handleBadCredentials(BadCredentialsException ex) {
        log.error(ex.getMessage());
        return new ErrorResponse(ex.getMessage(), ZonedDateTime.now());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleGlobal(Exception ex) {
        log.error(ex.getMessage());
        return new ErrorResponse("Internal server error: " + ex.getMessage(), ZonedDateTime.now());
    }
}