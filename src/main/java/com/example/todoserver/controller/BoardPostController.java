package com.example.todoserver.controller;

import com.example.todoserver.dto.common.PageResponse;
import com.example.todoserver.dto.post.*;
import com.example.todoserver.security.CustomUserDetails;
import com.example.todoserver.service.BoardPostService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class BoardPostController {

    private final BoardPostService boardPostService;

    @PostMapping
    public ResponseEntity<PostDetailResponse> create(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody PostCreateRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(boardPostService.create(user.getId(), request));
    }

    @GetMapping
    public ResponseEntity<PageResponse<PostSummaryResponse>> search(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String writer,
            Pageable pageable
    ) {
        return ResponseEntity.ok(boardPostService.search(title, writer, pageable));
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> findOne(@PathVariable Long postId) {
        return ResponseEntity.ok(boardPostService.findOne(postId));
    }

    @PutMapping("/{postId}")
    public ResponseEntity<PostDetailResponse> update(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long postId,
            @Valid @RequestBody PostUpdateRequest request
    ) {
        return ResponseEntity.ok(boardPostService.update(user.getId(), postId, request));
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long postId) {
        boardPostService.delete(user.getId(), postId);
        return ResponseEntity.noContent().build();
    }
}
