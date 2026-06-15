package com.example.todoserver.service;

import com.example.todoserver.domain.entity.Todo;
import com.example.todoserver.domain.entity.User;
import com.example.todoserver.domain.entity.UserRole;
import com.example.todoserver.dto.todo.TodoCreateRequest;
import com.example.todoserver.dto.todo.TodoResponse;
import com.example.todoserver.dto.todo.TodoUpdateRequest;
import com.example.todoserver.repository.TodoRepository;
import com.example.todoserver.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TodoServiceTest {

    @Mock
    TodoRepository todoRepository;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    TodoService todoService;

    @Test
    void create_todo() {
        User user = User.builder()
                .email("user@test.com")
                .password("pw")
                .nickname("user")
                .role(UserRole.ROLE_USER)
                .build();
        TodoCreateRequest request = new TodoCreateRequest("title", "content");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(todoRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TodoResponse response = todoService.create(1L, request);

        assertThat(response.title()).isEqualTo("title");
        assertThat(response.completed()).isFalse();
    }

    @Test
    void list_todos() {
        User user = User.builder()
                .email("user@test.com")
                .password("pw")
                .nickname("user")
                .role(UserRole.ROLE_USER)
                .build();
        Todo todo = Todo.of("t1", "c1", user);
        when(todoRepository.findAllByOwnerIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(todo));

        assertThat(todoService.findAll(1L)).hasSize(1);
    }

    @Test
    void update_todo() {
        User user = User.builder()
                .email("user@test.com")
                .password("pw")
                .nickname("user")
                .role(UserRole.ROLE_USER)
                .build();
        Todo todo = Todo.of("old", "old", user);
        TodoUpdateRequest request = new TodoUpdateRequest("new", "new");
        when(todoRepository.findByIdAndOwnerId(1L, 1L)).thenReturn(Optional.of(todo));

        TodoResponse response = todoService.update(1L, 1L, request);

        assertThat(response.title()).isEqualTo("new");
        assertThat(response.content()).isEqualTo("new");
    }
}
