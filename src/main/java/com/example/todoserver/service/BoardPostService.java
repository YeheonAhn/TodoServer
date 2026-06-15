package com.example.todoserver.service;

import com.example.todoserver.domain.entity.BoardPost;
import com.example.todoserver.domain.entity.User;
import com.example.todoserver.domain.entity.UserRole;
import com.example.todoserver.dto.common.PageResponse;
import com.example.todoserver.dto.post.*;
import com.example.todoserver.exception.BusinessException;
import com.example.todoserver.exception.ErrorCode;
import com.example.todoserver.repository.BoardPostRepository;
import com.example.todoserver.repository.UserRepository;
import com.example.todoserver.util.PostViewCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class BoardPostService {

    private final BoardPostRepository boardPostRepository;
    private final UserRepository userRepository;
    private final PostViewCounter postViewCounter;

    @Transactional
    public PostDetailResponse create(Long userId, PostCreateRequest request) {
        User writer = getUser(userId);
        BoardPost post = boardPostRepository.save(BoardPost.of(request.title(), request.content(), writer));
        return PostDetailResponse.from(post);
    }

    @Transactional(readOnly = true)
    public PageResponse<PostSummaryResponse> search(String title, String writer, Pageable pageable) {
        Page<BoardPost> page = boardPostRepository.search(normalize(title), normalize(writer), pageable);
        return PageResponse.from(page.map(PostSummaryResponse::from));
    }

    @Transactional
    public PostDetailResponse findOne(Long postId) {
        BoardPost post = boardPostRepository.findDetailById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
        boardPostRepository.increaseViewCount(postId);
        postViewCounter.record(postId);
        BoardPost refreshed = boardPostRepository.findDetailById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
        return PostDetailResponse.from(refreshed);
    }

    @Transactional
    public PostDetailResponse update(Long userId, Long postId, PostUpdateRequest request) {
        BoardPost post = getPost(postId);
        validateEditable(post, userId);
        post.update(request.title(), request.content());
        return PostDetailResponse.from(post);
    }

    @Transactional
    public void delete(Long userId, Long postId) {
        BoardPost post = getPost(postId);
        validateEditable(post, userId);
        boardPostRepository.delete(post);
    }

    @Transactional(readOnly = true)
    public PostViewStatsResponse getViewStats(Long postId) {
        BoardPost post = getPost(postId);
        return new PostViewStatsResponse(postId, post.getViewCount(), postViewCounter.getCount(postId));
    }

    private String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value;
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private BoardPost getPost(Long postId) {
        return boardPostRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }

    private void validateEditable(BoardPost post, Long userId) {
        User user = getUser(userId);
        if (!post.getWriter().getId().equals(userId) && user.getRole() != UserRole.ROLE_ADMIN) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
    }
}
