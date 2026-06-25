package com.support.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "consultation_message")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ConsultationMessage {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "session_id", nullable = false, length = 36)
    private String sessionId;

    /** 发送者类型 1:用户 2:AI助手 */
    @Column(name = "sender_type", nullable = false)
    private Integer senderType;

    /** 消息类型 1:文本 */
    @Column(name = "message_type")
    private Integer messageType;

    @Column(nullable = false, columnDefinition = "text")
    private String content;

    @Column(name = "emotion_tag", length = 50)
    private String emotionTag;

    @Column(name = "ai_model", length = 50)
    private String aiModel;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
