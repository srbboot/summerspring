package com.thc.summerspring.domain;

import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.UserDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
public class User extends AuditingFields {
    @Column(nullable = false)
    private String name;
    @Column(nullable = false, unique = true, updatable = false)
    private String username;
    @Column(nullable = false)
    private String password;

    //fetch 타입 바꾸고, toString 순환 참조 수정
    // mappedBy = "user"는 UserRoleType 엔티티의 user 필드에 의해 매핑되었음을 나타냅니다.
    // fetch = FetchType.EAGER는 User를 조회할 때 관련 UserRoleType 목록을 즉시 함께 로딩하도록 설정합니다.
    @OneToMany(mappedBy = "user", fetch = FetchType.EAGER, cascade = CascadeType.REMOVE)
    private List<UserRoleType> userRoleType = new ArrayList<>();

    //권한 관련한 기능 추가
    // getRoleList() 메서드를 통해 사용자가 가진 권한 목록을 가져올 수 있도록 편의성을 제공합니다.
    public List<UserRoleType> getRoleList(){
        if(!this.userRoleType.isEmpty()){
            return userRoleType;
        }
        return new ArrayList<>();
    }

    protected User() {}
    public User(Boolean deleted, String name, String username, String password) {
        this.deleted = deleted;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    public static User of(String name, String username, String password) {
        return new User(false, name, username, password);
    }

    public UserDto.CreateResDto toCreateResDto() {
        return UserDto.CreateResDto.builder().id(getId()).build();
    }

    public UserDto.LoginResDto toLoginResDto() {
        return UserDto.LoginResDto.builder().id(getId()).name(getName()).build();
    }
}