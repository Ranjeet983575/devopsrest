package com.example.awsdemo.dto;

public class HelloResponse {

    private final String message;
    private final String application;
    private final String status;

    public HelloResponse(String message, String application, String status) {
        this.message = message;
        this.application = application;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public String getApplication() {
        return application;
    }

    public String getStatus() {
        return status;
    }
}
