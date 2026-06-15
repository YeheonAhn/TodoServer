package com.example.todoserver.repository;

import com.example.todoserver.domain.entity.BoardPost;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BoardPostRepository extends JpaRepository<BoardPost, Long> {

    @Query(
            value = """
                    select distinct p from BoardPost p
                    join fetch p.writer
                    where (:title is null or lower(p.title) like lower(concat('%', :title, '%')))
                    and (:writer is null or lower(p.writerName) like lower(concat('%', :writer, '%')))
                    """,
            countQuery = """
                    select count(p) from BoardPost p
                    where (:title is null or lower(p.title) like lower(concat('%', :title, '%')))
                    and (:writer is null or lower(p.writerName) like lower(concat('%', :writer, '%')))
                    """
    )
    Page<BoardPost> search(@Param("title") String title, @Param("writer") String writer, Pageable pageable);

    @Query("""
            select distinct p from BoardPost p
            join fetch p.writer
            left join fetch p.comments c
            left join fetch c.writer
            where p.id = :id
            """)
    Optional<BoardPost> findDetailById(@Param("id") Long id);

    @Modifying
    @Query("update BoardPost p set p.viewCount = p.viewCount + 1 where p.id = :id")
    int increaseViewCount(@Param("id") Long id);
}
