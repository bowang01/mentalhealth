package com.support.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_session")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationSession {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "session_title", length = 200)
    private String sessionTitle;

    @CreationTimestamp
    @Column(name = "started_at", updatable = false)
    private LocalDateTime startedAt;

    /** 最后一次情绪分析结果(JSON) */
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "last_emotion_analysis", columnDefinition = "json")
    private String lastEmotionAnalysis;

    @Column(name = "last_emotion_updated_at")
    private LocalDateTime lastEmotionUpdatedAt;
}
