package com.example.todoserver.service;

import com.example.todoserver.domain.entity.Todo;
import com.example.todoserver.domain.entity.User;
import com.example.todoserver.dto.todo.TodoCreateRequest;
import com.example.todoserver.dto.todo.TodoResponse;
import com.example.todoserver.dto.todo.TodoUpdateRequest;
import com.example.todoserver.exception.BusinessException;
import com.example.todoserver.exception.ErrorCode;
import com.example.todoserver.repository.TodoRepository;
import com.example.todoserver.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TodoService {

    private final TodoRepository todoRepository;
    private final UserRepository userRepository;

    @Transactional
    public TodoResponse create(Long userId, TodoCreateRequest request) {
        User user = getUser(userId);
        Todo todo = todoRepository.save(Todo.of(request.title(), request.content(), user));
        return TodoResponse.from(todo);
    }

    @Transactional(readOnly = true)
    public List<TodoResponse> findAll(Long userId) {
        return todoRepository.findAllByOwnerIdOrderByCreatedAtDesc(userId).stream()
                .map(TodoResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public TodoResponse findOne(Long userId, Long todoId) {
        Todo todo = todoRepository.findByIdAndOwnerId(todoId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));
        return TodoResponse.from(todo);
    }

    @Transactional
    public TodoResponse update(Long userId, Long todoId, TodoUpdateRequest request) {
        Todo todo = todoRepository.findByIdAndOwnerId(todoId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));
        todo.update(request.title(), request.content());
        return TodoResponse.from(todo);
    }

    @Transactional
    public TodoResponse changeCompleted(Long userId, Long todoId, boolean completed) {
        Todo todo = todoRepository.findByIdAndOwnerId(todoId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));
        todo.changeCompleted(completed);
        return TodoResponse.from(todo);
    }

    @Transactional
    public void delete(Long userId, Long todoId) {
        Todo todo = todoRepository.findByIdAndOwnerId(todoId, userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.TODO_NOT_FOUND));
        todoRepository.delete(todo);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }
}
