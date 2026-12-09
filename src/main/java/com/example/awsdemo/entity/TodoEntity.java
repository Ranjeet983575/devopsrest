package com.example.awsdemo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "todos")
public class TodoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private boolean completed;

    @Column(name = "image_url", nullable = true, length = 2048)
    private String imageUrl;

    protected TodoEntity() {
    }

    public TodoEntity(Long id, String title, String description, boolean completed, String imageUrl) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.imageUrl = imageUrl;
    }

    public TodoEntity(String title, String description, boolean completed, String imageUrl) {
        this(null, title, description, completed, imageUrl);
    }

    public void update(String title, String description, boolean completed, String imageUrl) {
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.imageUrl = imageUrl;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public String getImageUrl() {
        return imageUrl;
    }
}
