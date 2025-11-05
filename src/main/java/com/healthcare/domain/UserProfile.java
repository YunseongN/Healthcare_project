package com.healthcare.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="user_profile")
public class UserProfile {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="account_id", nullable=false, unique=true)
    private Long accountId;

    @Column(name="is_public", nullable=false)
    private boolean isPublic = true;

    @Column(name="created_at", nullable=false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate public void onUpdate(){ this.updatedAt = LocalDateTime.now(); }

    public Long getId(){ return id; }
    public Long getAccountId(){ return accountId; }
    public void setAccountId(Long accountId){ this.accountId = accountId; }
    public boolean isPublic(){ return isPublic; }
    public void setPublic(boolean aPublic){ isPublic = aPublic; }
}
