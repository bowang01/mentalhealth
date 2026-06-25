package com.support.mentalhealth.entity;

import com.support.mentalhealth.enumclass.UserStatus;
import com.support.mentalhealth.enumclass.UserType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "user")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @UuidGenerator
    @Column(length = 36)
    private String id;

    @Column(nullable = false, length = 50, unique = true)
    private String username;

    @Column(length = 100, unique = true)
    private String email;

    @Column(length = 20, unique = true)
    private String phone;

    @Column(nullable = false)
    private String password;

    @Column(length = 100)
    private String nickname;

    @Column(length = 500)
    private String avatar;

    /** 性别 0:未知 1:男 2:女 */
    private Integer gender;

    private LocalDate birthday;

    /** 用户类型 1:普通用户 2:管理员 */
    @Column(name = "user_type")
    private Integer userType;

    /** 状态 0:禁用 1:正常 */
    private Integer status;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public boolean isActive() {
        return UserStatus.ACTIVE.getCode().equals(this.status);
    }

    public boolean  isAdmin() {
        return UserType.ADMIN.getCode().equals(this.userType);
    }
}
