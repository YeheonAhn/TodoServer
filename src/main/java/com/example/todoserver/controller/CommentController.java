package com.example.todoserver.controller;

import com.example.todoserver.dto.comment.CommentCreateRequest;
import com.example.todoserver.dto.comment.CommentResponse;
import com.example.todoserver.security.CustomUserDetails;
import com.example.todoserver.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(commentService.create(user.getId(), postId, request));
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> findAll(@PathVariable Long postId) {
        return ResponseEntity.ok(commentService.findAll(postId));
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long postId,
            @PathVariable Long commentId
    ) {
        commentService.delete(user.getId(), postId, commentId);
        return ResponseEntity.noContent().build();
    }
}
