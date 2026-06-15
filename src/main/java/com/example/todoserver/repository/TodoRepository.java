package com.example.todoserver.repository;

import com.example.todoserver.domain.entity.Todo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TodoRepository extends JpaRepository<Todo, Long> {

    List<Todo> findAllByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    Optional<Todo> findByIdAndOwnerId(Long id, Long ownerId);
}
