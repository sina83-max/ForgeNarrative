package com.narrativeforge.story.application;

import com.narrativeforge.story.api.CreateStoryRequest;
import com.narrativeforge.story.domain.Story;
import com.narrativeforge.story.domain.StoryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class StoryService {

    private static final Logger log = LoggerFactory.getLogger(StoryService.class);

    private final StoryRepository storyRepository;

    public StoryService(StoryRepository storyRepository) {
        this.storyRepository = storyRepository;
    }

    @Transactional
    public Story createStory(CreateStoryRequest request) {
        Story story = Story.create(request.title(), request.genre(), request.stylePrompt());
        Story saved = storyRepository.save(story);
        log.info("Story created storyId={} title=\"{}\"", saved.getId(), saved.getTitle());
        return saved;
    }

    @Transactional(readOnly = true)
    public Story getStory(UUID storyId) {
        return storyRepository.findById(storyId)
                .orElseThrow(() -> new StoryNotFoundException(storyId));
    }
}
