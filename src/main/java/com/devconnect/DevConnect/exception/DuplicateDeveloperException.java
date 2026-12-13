package com.devconnect.DevConnect.exception;

public class DuplicateDeveloperException extends RuntimeException {

    public DuplicateDeveloperException() {
        super("A developer with one or more unique profile fields already exists");
    }
}
