package com.support.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "knowledge_category")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KnowledgeCategory {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "parent_id", length = 36)
    private String parentId;

    @Column(name = "category_name", nullable = false, length = 100)
    private String categoryName;

    @Column(name = "category_code", length = 50, unique = true)
    private String categoryCode;

    @Column(columnDefinition = "text")
    private String description;

    @Column(name = "sort_order")
    private Integer sortOrder;

    /** 状态 0:禁用 1:启用 */
    private Integer status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
