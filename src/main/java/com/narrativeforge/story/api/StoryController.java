package com.narrativeforge.story.api;

import com.narrativeforge.story.application.StoryNotFoundException;
import com.narrativeforge.story.application.StoryService;
import com.narrativeforge.story.domain.Story;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/stories")
public class StoryController {

    private static final Logger log = LoggerFactory.getLogger(StoryController.class);

    private final StoryService storyService;

    public StoryController(StoryService storyService) {
        this.storyService = storyService;
    }

    @PostMapping
    public ResponseEntity<StoryResponse> createStory(@RequestBody CreateStoryRequest request) {
        log.info("Create story requested title=\"{}\"", request.title());
        Story created = storyService.createStory(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(StoryResponse.from(created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StoryResponse> getStory(@PathVariable("id") UUID id) {
        log.info("Get story requested storyId={}", id);
        Story story = storyService.getStory(id);
        return ResponseEntity.ok(StoryResponse.from(story));
    }

    @ExceptionHandler(StoryNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleNotFound(StoryNotFoundException ex) {
        log.warn("Story not found storyId={}", ex.getStoryId());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of(
                        "error", "NOT_FOUND",
                        "message", ex.getMessage(),
                        "storyId", ex.getStoryId().toString()
                ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleBadRequest(IllegalArgumentException ex) {
        log.warn("Invalid story request: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of(
                        "error", "BAD_REQUEST",
                        "message", ex.getMessage()
                ));
    }
}
