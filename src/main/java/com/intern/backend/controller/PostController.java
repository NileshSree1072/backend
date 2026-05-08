package com.intern.backend.controller;

import com.intern.backend.dto.CreateCommentRequest;
import com.intern.backend.dto.CreatePostRequest;
import com.intern.backend.entity.Comment;
import com.intern.backend.entity.Post;
import com.intern.backend.service.PostService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping
    public Post createPost(@Valid @RequestBody CreatePostRequest request) {
        return postService.createPost(request);
    }

    @PostMapping("/{postId}/comments")
    public Comment addComment(
            @PathVariable Long postId,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return postService.addComment(postId, request);
    }

    @GetMapping("/{postId}/virality")
    public String getVirality(@PathVariable Long postId) {
        return postService.getViralityScore(postId);
    }

    @GetMapping("/{id}")
    public Post getPost(@PathVariable Long id) {
        return postService.getPost(id);
    }
}