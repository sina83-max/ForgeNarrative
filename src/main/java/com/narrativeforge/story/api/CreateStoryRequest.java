package com.narrativeforge.story.api;

/**
 * Request body for creating a new Story.
 */
public record CreateStoryRequest(
        String title,
        String genre,
        String stylePrompt
) {
}
