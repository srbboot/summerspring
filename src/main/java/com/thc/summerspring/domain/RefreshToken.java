package com.thc.summerspring.domain;

import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class RefreshToken extends AuditingFields{

    String content;
    Long userId;

    protected RefreshToken(){}
    private RefreshToken(Boolean deleted, String content, Long userId) {
        this.deleted = deleted;
        this.content = content;
        this.userId = userId;
    }
    public static RefreshToken of(String content, Long userId) {
        return new RefreshToken(false, content, userId);
    }
}
