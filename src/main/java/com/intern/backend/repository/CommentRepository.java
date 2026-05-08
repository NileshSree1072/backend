package com.intern.backend.repository;

import com.intern.backend.entity.Comment;
import com.intern.backend.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    long countByPost(Post post);
}