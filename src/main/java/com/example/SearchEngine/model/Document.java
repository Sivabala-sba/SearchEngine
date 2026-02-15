package com.example.SearchEngine.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "documents")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Document {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String url;

    @Column(length = 1000)
    private String title;

    @Column(columnDefinition = "LONGTEXT")
    private String rawHtml;

    @Column(columnDefinition = "LONGTEXT")
    private String cleanedText;

    private String domain;

    @Enumerated(EnumType.STRING)
    private CrawlStatus crawlStatus;

    private Integer httpStatus;

    private String contentHash;

    private LocalDateTime lastCrawled;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
