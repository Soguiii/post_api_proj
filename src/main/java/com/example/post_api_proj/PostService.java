package com.example.post_api_proj;

import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;
import org.springframework.web.multipart.MultipartFile;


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

    public Post upvotePost(int id){
        Post post = getPostById(id);
        post.setVotes(post.getVotes() + 1 );
        return postRepository.save(post);
    }

    public Post downvotePost(int id){
        Post post = getPostById(id);
        post.setVotes(post.getVotes() - 1);
        return postRepository.save(post);
    }

    public Post uploadImage(int id, MultipartFile file){
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Image file is required"); 
        }

        Post post = getPostById(id);

        try {
            Path uploadDir = Paths.get("uploads");
            Files.createDirectories(uploadDir);

            String filename =UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), filePath);

            post.setImageUrl("/uploads/" + filename);
             return postRepository.save(post);

        } catch (Exception e) {
           throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to save image");
        }

    }
}
