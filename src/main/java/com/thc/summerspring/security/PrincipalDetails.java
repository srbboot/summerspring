package com.thc.summerspring.security;

import com.thc.summerspring.domain.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class PrincipalDetails implements UserDetails {

    private final User user;

    public PrincipalDetails(User user) {
        this.user = user;
    }

    /**
     * 사용자의 권한 목록을 반환하는 함수.
     * Spring Security의 권한은 "ROLE_" 접두사로 시작하는 것이 관례입니다.
     */
    /**
     * 이 메서드는 User 엔티티의 getRoleList()를 호출하여 UserRoleType 목록을 가져옵니다.
     * 각 UserRoleType에서 RoleType을 얻고, getTypeName()을 통해 실제 권한 이름(ROLE_USER 등)을 가져옵니다.
     * 이렇게 얻은 권한 문자열을 Spring Security가 이해할 수 있는 GrantedAuthority 객체로 변환하여 반환합니다.
     * 이 과정을 통해 Spring Security는 사용자의 권한을 인식하고, @PreAuthorize 같은 어노테이션을 통해 권한을 체크할 수 있게 됩니다.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Collection<GrantedAuthority> authorities = new ArrayList<>();
        user.getRoleList().forEach(userRoleType -> {
            authorities.add(() -> userRoleType.getRoleType().getTypeName());
        });
        return authorities;
//        return List.of();
    }

    public User getUser() {
        return user;
    }

    // 비밀번호를 반환.
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    // 사용자의 고유 ID(여기서는 username)를 반환합니다.
    @Override
    public String getUsername() {
        return user.getUsername();
    }

    // 계정의 만료 여부를 반환.
    @Override
    public boolean isAccountNonExpired() {
//        return UserDetails.super.isAccountNonExpired();
        return true;
    }

    // 계정의 잠금 여부를 반환.
    @Override
    public boolean isAccountNonLocked() {
//        return UserDetails.super.isAccountNonLocked();
        return true;
    }

    // 비밀번호 만료 여부를 반환.
    @Override
    public boolean isCredentialsNonExpired() {
//        return UserDetails.super.isCredentialsNonExpired();
        return true;
    }

    // 계정의 활성화 여부를 반환.
    @Override
    public boolean isEnabled() {
//        return UserDetails.super.isEnabled();
        return true;
    }
}
