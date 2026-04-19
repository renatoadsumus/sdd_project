package com.example.service;

import com.example.dto.PostDto;
import com.example.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {

    private final PostRepository postRepository;

    @Cacheable(value = "posts", unless = "#result.isEmpty()")
    public Mono<List<PostDto>> getAllPosts() {
        log.info("Service: fetching all posts");
        
        return postRepository.fetchAllPosts()
                .collectList()
                .doOnSuccess(posts -> log.info("Successfully fetched {} posts", posts.size()))
                .doOnError(error -> log.error("Service error: {}", error.getMessage()));
    }

    public Mono<PostDto> getPostById(Integer id) {
        log.info("Service: fetching post with id: {}", id);
        
        return getAllPosts()
                .flatMapMany(Flux::fromIterable)
                .filter(post -> post.id().equals(id))
                .singleOrEmpty()
                .switchIfEmpty(Mono.defer(() -> {
                    log.warn("Post with id {} not found", id);
                    return Mono.empty();
                }));
    }
}
