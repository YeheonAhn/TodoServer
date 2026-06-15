package com.example.todoserver.config;

import com.example.todoserver.domain.entity.*;
import com.example.todoserver.repository.BoardPostRepository;
import com.example.todoserver.repository.CommentRepository;
import com.example.todoserver.repository.TodoRepository;
import com.example.todoserver.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {

    @Bean
    CommandLineRunner init(
            UserRepository userRepository,
            TodoRepository todoRepository,
            BoardPostRepository boardPostRepository,
            CommentRepository commentRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }

            User user1 = userRepository.save(User.builder()
                    .email("user1@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .nickname("user1")
                    .role(UserRole.ROLE_USER)
                    .build());

            User user2 = userRepository.save(User.builder()
                    .email("user2@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .nickname("user2")
                    .role(UserRole.ROLE_USER)
                    .build());

            User admin = userRepository.save(User.builder()
                    .email("admin@test.com")
                    .password(passwordEncoder.encode("password123"))
                    .nickname("admin")
                    .role(UserRole.ROLE_ADMIN)
                    .build());

            Todo todo1 = todoRepository.save(Todo.of("Spring Security 공부", "JWT 인증 구조를 정리한다.", user1));
            Todo todo2 = todoRepository.save(Todo.of("게시판 기능 구현", "댓글과 조회수까지 완성한다.", user1));
            Todo todo3 = todoRepository.save(Todo.of("테스트 코드 작성", "Service와 Controller를 검증한다.", user2));
            todo1.changeCompleted(true);
            todoRepository.save(todo1);
            todoRepository.save(todo2);
            todoRepository.save(todo3);

            BoardPost post1 = boardPostRepository.save(BoardPost.of("첫 번째 게시글", "게시판 샘플 데이터입니다.", user1));
            BoardPost post2 = boardPostRepository.save(BoardPost.of("두 번째 게시글", "검색과 페이징을 확인합니다.", user2));
            BoardPost post3 = boardPostRepository.save(BoardPost.of("관리자 공지", "관리자 권한 예시입니다.", admin));

            commentRepository.save(Comment.of("좋은 글입니다.", user2, post1));
            commentRepository.save(Comment.of("실무형 구조가 잘 보입니다.", user1, post2));
            commentRepository.save(Comment.of("관리자 댓글 예시입니다.", admin, post1));
            commentRepository.save(Comment.of("공지 확인했습니다.", user1, post3));
        };
    }
}
