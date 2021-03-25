package com.alivecor.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletResponse;
import javax.validation.constraints.NotNull;

@RestControllerAdvice
public class AlivecorControllerAdvice {
    static Logger logger = LoggerFactory.getLogger(AlivecorControllerAdvice.class);

    public static HttpStatus getHttpStatus(AlivecorException.Reason reason) {
        logger.info(" inside getHttpStatus " + reason);
        switch (reason) {
            case BadRequest:
                return HttpStatus.BAD_REQUEST;
            case Forbidden:
                return HttpStatus.FORBIDDEN;
            case Unauthorized:
                return HttpStatus.UNAUTHORIZED;
            case Conflict:
                return HttpStatus.CONFLICT;
            case NotModified:
                return HttpStatus.NOT_MODIFIED;
            case NoContent:
                return HttpStatus.NO_CONTENT;
            case NotAcceptable:
                return HttpStatus.NOT_ACCEPTABLE;
            case NotFound:
                return HttpStatus.NOT_FOUND;
            case ProxyAuthentication:
                return HttpStatus.PROXY_AUTHENTICATION_REQUIRED;
                
            default:
                return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }

    @ExceptionHandler(AlivecorException.class)
    protected ResponseEntity<ApiExceptionResponse> handleExceptionInternal(AlivecorException ex, HttpServletResponse response) {
        logger.info(" Inside handleExceptionInternal {}" + ex);
        return buildResponseEntity(ex, response);
    }

    @NotNull
    private ResponseEntity<ApiExceptionResponse> buildResponseEntity(AlivecorException ex, HttpServletResponse response) {
        logger.info(" Inside buildResponseEntity {}" + ex);
        return ResponseEntity.status(getHttpStatus(ex.getReason())).body(new ApiExceptionResponse(ex));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    protected ResponseEntity<ApiExceptionResponse> handleIntegrityViolationException(DataIntegrityViolationException ex) {
        ApiExceptionResponse response =
            new ApiExceptionResponse(HttpStatus.BAD_REQUEST, "SQL constraint violation", ex.getMessage());
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    protected ResponseEntity handleEverythingElse(Exception ex) {
        logger.error("Can not complete the request.", ex);
        ApiExceptionResponse response =
            new ApiExceptionResponse(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error", ex.getMessage());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}