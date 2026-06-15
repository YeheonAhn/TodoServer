package com.example.todoserver.service;

import com.example.todoserver.domain.entity.BoardPost;
import com.example.todoserver.domain.entity.Comment;
import com.example.todoserver.domain.entity.User;
import com.example.todoserver.domain.entity.UserRole;
import com.example.todoserver.dto.comment.CommentCreateRequest;
import com.example.todoserver.dto.comment.CommentResponse;
import com.example.todoserver.exception.BusinessException;
import com.example.todoserver.exception.ErrorCode;
import com.example.todoserver.repository.BoardPostRepository;
import com.example.todoserver.repository.CommentRepository;
import com.example.todoserver.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final BoardPostRepository boardPostRepository;
    private final UserRepository userRepository;

    @Transactional
    public CommentResponse create(Long userId, Long postId, CommentCreateRequest request) {
        User writer = getUser(userId);
        BoardPost post = getPost(postId);
        Comment comment = commentRepository.save(Comment.of(request.content(), writer, post));
        return CommentResponse.from(comment);
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> findAll(Long postId) {
        return commentRepository.findAllByPostIdOrdered(postId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    @Transactional
    public void delete(Long userId, Long postId, Long commentId) {
        Comment comment = commentRepository.findByIdAndPostId(commentId, postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.COMMENT_NOT_FOUND));
        User user = getUser(userId);
        if (!comment.getWriter().getId().equals(userId) && user.getRole() != UserRole.ROLE_ADMIN) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        commentRepository.delete(comment);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
    }

    private BoardPost getPost(Long postId) {
        return boardPostRepository.findById(postId)
                .orElseThrow(() -> new BusinessException(ErrorCode.POST_NOT_FOUND));
    }
}
