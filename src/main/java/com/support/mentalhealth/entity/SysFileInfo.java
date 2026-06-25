package com.support.mentalhealth.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;

@Entity
@Table(name = "sys_file_info")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SysFileInfo {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(name = "original_name", nullable = false)
    private String originalName;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    /** IMG/PDF/TXT/DOC/XLS等 */
    @Column(name = "file_type", nullable = false, length = 20)
    private String fileType;

    @Column(name = "business_type", length = 50)
    private String businessType;

    @Column(name = "business_id", length = 36)
    private String businessId;

    @Column(name = "business_field", length = 50)
    private String businessField;

    @Column(name = "upload_user_id", length = 36)
    private String uploadUserId;

    /** 是否临时文件 0:否 1:是 */
    @Column(name = "is_temp", nullable = false)
    private Boolean isTemp;

    /** 状态 0:删除 1:正常 */
    @Column(nullable = false)
    private Boolean status;

    @CreationTimestamp
    @Column(name = "create_time", nullable = false, updatable = false)
    private LocalDateTime createTime;

    @Column(name = "expire_time")
    private LocalDateTime expireTime;
}