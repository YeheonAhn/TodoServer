package com.example.todoserver.controller;

import com.example.todoserver.dto.post.PostViewStatsResponse;
import com.example.todoserver.security.CustomUserDetails;
import com.example.todoserver.service.BoardPostService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/posts")
@RequiredArgsConstructor
public class AdminController {

    private final BoardPostService boardPostService;

    @DeleteMapping("/{postId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long postId) {
        boardPostService.delete(user.getId(), postId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{postId}/view-stats")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PostViewStatsResponse> viewStats(@PathVariable Long postId) {
        return ResponseEntity.ok(boardPostService.getViewStats(postId));
    }
}
