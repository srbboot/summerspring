package com.thc.summerspring.domain;

import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.UserDto;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
public class User extends AuditingFields {
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true, updatable = false)
    private String userId;
    @Column(nullable = false)
    private String password;

    protected User() {}
    public User(Boolean deleted, String name, String userId, String password) {
        this.deleted = deleted;
        this.name = name;
        this.userId = userId;
        this.password = password;
    }

    public static User of(String name, String userId, String password) {
        return new User(false, name, userId, password);
    }

    public DefaultDto.CreateResDto toCreateResDto() {
        return DefaultDto.CreateResDto.builder().id(getId()).build();
    }

    public UserDto.LoginResDto toLoginResDto() {
        return UserDto.LoginResDto.builder().id(getId()).name(getName()).build();
    }
}