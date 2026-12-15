package com.example.post_api_proj;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    public Post createPost(CreatePostRequest incomingPost) {
        Post newPost = new Post(incomingPost.title(), incomingPost.content());
        return postRepository.save(newPost);
    }

    public Post getPostById(int id) {
        return postRepository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Post not found"));
    }

    public Post updatePost(int id, UpdatePostRequest incomingPost){
        Post existingPost = getPostById(id);
        existingPost.setTitle(incomingPost.title());
        existingPost.setContent(incomingPost.content());
        return postRepository.save(existingPost);
    }

    public void deletePost(int id){
        Post existingPost = getPostById(id);
        postRepository.delete(existingPost);
    }
}
