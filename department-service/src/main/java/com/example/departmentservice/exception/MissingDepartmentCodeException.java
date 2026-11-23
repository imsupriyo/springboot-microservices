package com.example.departmentservice.exception;

public class MissingDepartmentCodeException extends RuntimeException {
    public MissingDepartmentCodeException() {
        super("departmentCode is required");
    }
}
