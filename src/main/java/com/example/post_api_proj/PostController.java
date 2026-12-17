package com.example.post_api_proj;

import java.util.List;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@CrossOrigin(origins ="*" )
@RestController
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping("/posts")
    public List<Post> getPosts() {
        return postService.getAllPosts();
    }
    @GetMapping("/posts/{id}")
    public Post gePostbyId(@PathVariable int id) {
        return postService.getPostById(id);
    }

    
    @PostMapping("/posts/{id}/upvote")
    public Post upvotePost(@PathVariable int id) {
    
        return postService.upvotePost(id);
    }

    @PostMapping("/posts/{id}/downvote")
    public Post downvotePost(@PathVariable int id) {
    
        return postService.downvotePost(id);
    }

   @PostMapping("/posts")
    @ResponseStatus(HttpStatus.CREATED)
        public Post createPost(@Valid @RequestBody CreatePostRequest newPost) {
        return postService.createPost(newPost);
    }
    @PostMapping("/posts/{id}/image")
    public Post uploadImage(@PathVariable int id, @RequestParam("file") MultipartFile file) {        
        return postService.uploadImage(id, file);
    }
    
    @PutMapping("/posts/{id}")
    public Post updatePost(@PathVariable int id, @Valid @RequestBody UpdatePostRequest updatedPost) {
        
        return postService.updatePost(id, updatedPost);
    }
    @DeleteMapping("/posts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@PathVariable int id) {
        postService.deletePost(id);
    }
}