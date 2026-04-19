package com.example.repository;

import com.example.dto.PostDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.util.retry.Retry;

import java.time.Duration;

@Repository
@RequiredArgsConstructor
@Slf4j
public class PostRepository {

    private final WebClient webClient;

    public Flux<PostDto> fetchAllPosts() {
        log.info("Fetching all posts from external API");
        
        return webClient.get()
                .uri("/posts")
                .retrieve()
                .bodyToFlux(PostDto.class)
                .doOnError(error -> log.error("Error fetching posts: {}", error.getMessage()))
                .retryWhen(Retry.backoff(3, Duration.ofSeconds(1))
                        .maxBackoff(Duration.ofSeconds(5))
                        .doBeforeRetry(signal -> log.warn("Retrying fetch, attempt {}", signal.totalRetries() + 1)))
                .doOnNext(post -> log.debug("Fetched post id: {}", post.id()));
    }
}
