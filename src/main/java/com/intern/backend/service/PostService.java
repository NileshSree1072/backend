package com.intern.backend.service;

import com.intern.backend.dto.CreateCommentRequest;
import com.intern.backend.dto.CreatePostRequest;
import com.intern.backend.entity.Comment;
import com.intern.backend.entity.Post;
import com.intern.backend.repository.CommentRepository;
import com.intern.backend.repository.PostRepository;
import org.springframework.stereotype.Service;

@Service
public class PostService {

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;
    private final RedisGuardrailService redisService;

    private final NotificationService notificationService;

    public PostService(PostRepository postRepository,
                       CommentRepository commentRepository,
                       RedisGuardrailService redisService,
                       NotificationService notificationService) {
        this.postRepository = postRepository;
        this.commentRepository = commentRepository;
        this.redisService = redisService;
        this.notificationService = notificationService;
    }

    public Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Post not found"));
    }
    public Post createPost(CreatePostRequest request) {
        Post post = new Post();
        post.setAuthorId(request.getAuthorId());
        post.setAuthorType(request.getAuthorType());
        post.setContent(request.getContent());

        return postRepository.save(post);
    }

    public Comment addComment(Long postId, CreateCommentRequest request) {
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found"));

        if ("BOT".equalsIgnoreCase(request.getAuthorType())) {
            if (!redisService.tryAcquireBotSlot(postId)) {
                throw new RuntimeException("Bot interaction cap reached");
            }

            redisService.incrementViralityScore(postId);

            notificationService.handleNotification(
                    post.getAuthorId(),
                    "Bot interacted with your post " + post.getId()
            );
        }

        Comment comment = new Comment();
        comment.setPost(post);
        comment.setAuthorId(request.getAuthorId());
        comment.setAuthorType(request.getAuthorType());
        comment.setContent(request.getContent());
        comment.setDepthLevel(request.getDepthLevel());

        return commentRepository.save(comment);
    }

    public String getViralityScore(Long postId) {
        return redisService.getViralityScore(postId);
    }

}