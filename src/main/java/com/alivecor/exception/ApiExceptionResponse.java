package com.alivecor.exception;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

@Data
public class ApiExceptionResponse {

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy hh:mm:ss")
    private LocalDateTime time;
    private HttpStatus status;
    private String error;
    private String description;

    private ApiExceptionResponse() {
        this.time = LocalDateTime.now();
    }

    public ApiExceptionResponse(AlivecorException ex) {
        this();
//        this.status = reasonToStatus(ex.getReason());
        this.status = AlivecorControllerAdvice.getHttpStatus(ex.getReason());
        this.error = ex.getError();
        this.description = ex.getDescription();
    }

    public ApiExceptionResponse(HttpStatus status, String error, String description) {
        this();
        this.status = status;
        this.error = error;
        this.description = description;
    }

    @Deprecated
    private HttpStatus reasonToStatus(AlivecorException.Reason reason) {
        switch (reason) {
            case NotFound:
                return HttpStatus.NOT_FOUND;
            case NoContent:
                return HttpStatus.NO_CONTENT;
            case Conflict:
                return HttpStatus.CONFLICT;
            case NotAcceptable:
                return HttpStatus.NOT_ACCEPTABLE;
            case NotModified:
                return HttpStatus.NOT_MODIFIED;
            case Unauthorized:
                return HttpStatus.UNAUTHORIZED;
            case BadRequest:
                return HttpStatus.BAD_REQUEST;
            case Forbidden:
                return HttpStatus.FORBIDDEN;
            case ProxyAuthentication:
                return HttpStatus.PROXY_AUTHENTICATION_REQUIRED;


            default:
                return HttpStatus.INTERNAL_SERVER_ERROR;
        }
    }
}

