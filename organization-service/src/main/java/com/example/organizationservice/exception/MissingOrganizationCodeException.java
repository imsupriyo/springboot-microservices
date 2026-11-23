package com.example.organizationservice.exception;

public class MissingOrganizationCodeException extends RuntimeException {
    public MissingOrganizationCodeException() {
        super("organizationCode is required");
    }
}
