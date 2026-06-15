package com.example.todoserver.service;

import com.example.todoserver.domain.entity.BoardPost;
import com.example.todoserver.domain.entity.User;
import com.example.todoserver.domain.entity.UserRole;
import com.example.todoserver.dto.post.PostCreateRequest;
import com.example.todoserver.dto.post.PostDetailResponse;
import com.example.todoserver.dto.post.PostUpdateRequest;
import com.example.todoserver.repository.BoardPostRepository;
import com.example.todoserver.repository.UserRepository;
import com.example.todoserver.util.PostViewCounter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BoardPostServiceTest {

    @Mock
    BoardPostRepository boardPostRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    PostViewCounter postViewCounter;
    @InjectMocks
    BoardPostService boardPostService;

    @Test
    void create_post() {
        User user = User.builder()
                .email("writer@test.com")
                .password("pw")
                .nickname("writer")
                .role(UserRole.ROLE_USER)
                .build();
        PostCreateRequest request = new PostCreateRequest("title", "content");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(boardPostRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        PostDetailResponse response = boardPostService.create(1L, request);

        assertThat(response.title()).isEqualTo("title");
        assertThat(response.writerName()).isEqualTo("writer");
    }

    @Test
    void update_post_when_owner() {
        User user = User.builder()
                .email("writer@test.com")
                .password("pw")
                .nickname("writer")
                .role(UserRole.ROLE_USER)
                .build();
        ReflectionTestUtils.setField(user, "id", 1L);
        BoardPost post = BoardPost.of("old", "old", user);
        PostUpdateRequest request = new PostUpdateRequest("new", "new");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(boardPostRepository.findById(1L)).thenReturn(Optional.of(post));

        PostDetailResponse response = boardPostService.update(1L, 1L, request);

        assertThat(response.title()).isEqualTo("new");
    }
}
