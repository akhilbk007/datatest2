package com.alivecor.exception;


import lombok.Data;

@Data
public class AlivecorException extends RuntimeException {

    private String error;
    private Reason reason;
    private String description;

    public AlivecorException(String error) {
        super(error);
        this.error = error;
    }

    public AlivecorException(Reason reason, String error, String description) {
        this(error);
        this.reason = reason;
        this.description = description;

    }

    public enum Reason {
        NotFound, NotAcceptable, NoContent, Conflict, NotModified, Unauthorized, BadRequest, Forbidden,
        ProxyAuthentication
    }

}