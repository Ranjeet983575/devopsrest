package com.example.awsdemo.service;

import com.example.awsdemo.dto.Todo;
import com.example.awsdemo.entity.TodoEntity;
import com.example.awsdemo.repository.TodoRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {

    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    public List<Todo> findAll() {
        return todoRepository.findAll(Sort.by(Sort.Direction.ASC, "id")).stream()
                .map(this::toTodoDto)
                .toList();
    }

    public Optional<Todo> findById(long id) {
        return todoRepository.findById(id).map(this::toTodoDto);
    }

    public Todo create(String title, String description, String imageUrl) {
        TodoEntity entity = new TodoEntity(title, description, false, imageUrl);
        return toTodoDto(todoRepository.save(entity));
    }

    public Optional<Todo> update(long id, String title, String description, boolean completed, String imageUrl) {
        return todoRepository.findById(id)
                .map(entity -> {
                    entity.update(title, description, completed, imageUrl);
                    return todoRepository.save(entity);
                })
                .map(this::toTodoDto);
    }

    public boolean delete(long id) {
        if (!todoRepository.existsById(id)) {
            return false;
        }
        todoRepository.deleteById(id);
        return true;
    }

    private Todo toTodoDto(TodoEntity entity) {
        return new Todo(entity.getId(), entity.getTitle(), entity.getDescription(),
                entity.isCompleted(), entity.getImageUrl());
    }
}
