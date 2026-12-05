package com.example.awsdemo.service;

import com.example.awsdemo.dto.Todo;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TodoService {

    private final AtomicLong nextId = new AtomicLong(1);
    private final ConcurrentHashMap<Long, Todo> todos = new ConcurrentHashMap<>();

    public List<Todo> findAll() {
        return todos.values().stream()
                .sorted(Comparator.comparingLong(Todo::id))
                .toList();
    }

    public Optional<Todo> findById(long id) {
        return Optional.ofNullable(todos.get(id));
    }

    public Todo create(String title, String description) {
        Todo todo = new Todo(nextId.getAndIncrement(), title, description, false);
        todos.put(todo.id(), todo);
        return todo;
    }

    public Optional<Todo> update(long id, String title, String description, boolean completed) {
        return Optional.ofNullable(todos.computeIfPresent(
                id, (key, current) -> new Todo(id, title, description, completed)));
    }

    public boolean delete(long id) {
        return todos.remove(id) != null;
    }
}
