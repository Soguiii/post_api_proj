package com.example.post_api_proj;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service 
public class PostService {
    private final List<Post> posts = new ArrayList<>(List.of(
        new Post(1, "First Post", "Spring Boot Is Running")
    ));
    private int nextId = 2;

    public List<Post> getAllPosts(){
        return posts;
    }
    
    public Post createPost (Post incomingPost){
        Post savedPost = new Post(nextId++, incomingPost.title(), incomingPost.content());
        posts.add(savedPost);
        return savedPost;
    }
}
