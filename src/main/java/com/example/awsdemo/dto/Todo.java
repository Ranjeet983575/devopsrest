package com.example.awsdemo.dto;

public record Todo(long id, String title, String description, boolean completed, String imageUrl) {
}
