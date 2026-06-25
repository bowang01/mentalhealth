package com.support.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "emotion_diary",
        uniqueConstraints = @UniqueConstraint(name = "user_date_unique",
                columnNames = {"user_id", "diary_date"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmotionDiary {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "diary_date", nullable = false)
    private LocalDate diaryDate;

    /** 情绪评分(1-10) */
    @Column(name = "mood_score", nullable = false)
    private Integer moodScore;

    @Column(name = "dominant_emotion", length = 50)
    private String dominantEmotion;

    @Column(name = "emotion_triggers", columnDefinition = "text")
    private String emotionTriggers;

    @Column(name = "diary_content", columnDefinition = "text")
    private String diaryContent;

    /** 睡眠质量(1-5) */
    @Column(name = "sleep_quality")
    private Integer sleepQuality;

    /** 压力水平(1-5) */
    @Column(name = "stress_level")
    private Integer stressLevel;

    /** AI情绪分析结果(JSON字符串) */
    @Column(name = "ai_emotion_analysis", columnDefinition = "text")
    private String aiEmotionAnalysis;

    @Column(name = "ai_analysis_updated_at")
    private LocalDateTime aiAnalysisUpdatedAt;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
