package com.example.todoserver.repository;

import com.example.todoserver.domain.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    @Query("""
            select c from Comment c
            join fetch c.writer
            where c.post.id = :postId
            order by c.createdAt asc
            """)
    List<Comment> findAllByPostIdOrdered(@Param("postId") Long postId);

    Optional<Comment> findByIdAndPostId(Long id, Long postId);
}
