package com.narrativeforge.story.application;

import java.util.UUID;

public class StoryNotFoundException extends RuntimeException {

    private final UUID storyId;

    public StoryNotFoundException(UUID storyId) {
        super("Story not found: " + storyId);
        this.storyId = storyId;
    }

    public UUID getStoryId() {
        return storyId;
    }
}
