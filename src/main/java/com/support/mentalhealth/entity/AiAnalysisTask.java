package com.support.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "ai_analysis_task")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AiAnalysisTask {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "diary_id", nullable = false, length = 36)
    private String diaryId;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    /** PENDING / PROCESSING / COMPLETED / FAILED */
    @Column(nullable = false, length = 20)
    private String status;

    /** AUTO / MANUAL / ADMIN / BATCH */
    @Column(name = "task_type", nullable = false, length = 20)
    private String taskType;

    /** 优先级 1:低 2:正常 3:高 4:紧急 */
    @Column(nullable = false)
    private Integer priority;

    @Column(name = "retry_count", nullable = false)
    private Integer retryCount;

    @Column(name = "max_retry_count", nullable = false)
    private Integer maxRetryCount;

    @Column(name = "error_message", columnDefinition = "text")
    private String errorMessage;

    @Column(name = "started_at")
    private LocalDateTime startedAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
