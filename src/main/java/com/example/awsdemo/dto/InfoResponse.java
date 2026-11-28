package com.example.awsdemo.dto;

public class InfoResponse {

    private final String application;
    private final String version;
    private final String javaVersion;

    public InfoResponse(String application, String version, String javaVersion) {
        this.application = application;
        this.version = version;
        this.javaVersion = javaVersion;
    }

    public String getApplication() {
        return application;
    }

    public String getVersion() {
        return version;
    }

    public String getJavaVersion() {
        return javaVersion;
    }
}
