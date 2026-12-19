package com.narrativeforge.story.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/**
 * Story aggregate root.
 *
 * <p>Holds the core metadata for a narrative. Story content evolves through events
 * (see later phases); this entity captures the current state of the story.</p>
 */
@Entity
@Table(name = "stories")
public class Story {

    @Id
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "genre")
    private String genre;

    @Column(name = "style_prompt", length = 2000)
    private String stylePrompt;

    @Column(name = "summary", length = 4000)
    private String summary;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StoryStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Story() {
        // JPA
    }

    private Story(UUID id, String title, String genre, String stylePrompt, String summary,
                  StoryStatus status, Instant createdAt, Instant updatedAt) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.stylePrompt = stylePrompt;
        this.summary = summary;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    /**
     * Factory for creating a new Story in DRAFT status.
     */
    public static Story create(String title, String genre, String stylePrompt) {
        Objects.requireNonNull(title, "title must not be null");
        if (title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        Instant now = Instant.now();
        return new Story(UUID.randomUUID(), title.trim(), genre, stylePrompt, null, StoryStatus.DRAFT, now, now);
    }

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        if (this.id == null) {
            this.id = UUID.randomUUID();
        }
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        if (this.updatedAt == null) {
            this.updatedAt = now;
        }
        if (this.status == null) {
            this.status = StoryStatus.DRAFT;
        }
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getGenre() {
        return genre;
    }

    public String getStylePrompt() {
        return stylePrompt;
    }

    public String getSummary() {
        return summary;
    }

    public StoryStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
