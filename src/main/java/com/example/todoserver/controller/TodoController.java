package com.example.todoserver.controller;

import com.example.todoserver.dto.todo.TodoCreateRequest;
import com.example.todoserver.dto.todo.TodoResponse;
import com.example.todoserver.dto.todo.TodoUpdateRequest;
import com.example.todoserver.security.CustomUserDetails;
import com.example.todoserver.service.TodoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/todos")
@RequiredArgsConstructor
public class TodoController {

    private final TodoService todoService;

    @PostMapping
    public ResponseEntity<TodoResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody TodoCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(todoService.create(user.getId(), request));
    }

    @GetMapping
    public ResponseEntity<List<TodoResponse>> findAll(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(todoService.findAll(user.getId()));
    }

    @GetMapping("/{todoId}")
    public ResponseEntity<TodoResponse> findOne(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long todoId) {
        return ResponseEntity.ok(todoService.findOne(user.getId(), todoId));
    }

    @PutMapping("/{todoId}")
    public ResponseEntity<TodoResponse> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long todoId,
            @Valid @RequestBody TodoUpdateRequest request
    ) {
        return ResponseEntity.ok(todoService.update(user.getId(), todoId, request));
    }

    @PatchMapping("/{todoId}/completed")
    public ResponseEntity<TodoResponse> changeCompleted(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long todoId,
            @RequestParam boolean completed
    ) {
        return ResponseEntity.ok(todoService.changeCompleted(user.getId(), todoId, completed));
    }

    @DeleteMapping("/{todoId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long todoId) {
        todoService.delete(user.getId(), todoId);
        return ResponseEntity.noContent().build();
    }
}
