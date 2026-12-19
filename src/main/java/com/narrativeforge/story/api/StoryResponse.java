package com.narrativeforge.story.api;

import com.narrativeforge.story.domain.Story;
import com.narrativeforge.story.domain.StoryStatus;

import java.time.Instant;
import java.util.UUID;

/**
 * API response representing a Story.
 */
public record StoryResponse(
        UUID id,
        String title,
        String genre,
        String stylePrompt,
        String summary,
        StoryStatus status,
        Instant createdAt,
        Instant updatedAt
) {

    public static StoryResponse from(Story story) {
        return new StoryResponse(
                story.getId(),
                story.getTitle(),
                story.getGenre(),
                story.getStylePrompt(),
                story.getSummary(),
                story.getStatus(),
                story.getCreatedAt(),
                story.getUpdatedAt()
        );
    }
}
