package com.thc.summerspring.dto;

import com.thc.summerspring.domain.Notice;
import com.thc.summerspring.domain.User;
import lombok.*;
import lombok.experimental.SuperBuilder;

public class UserDto {

    @AllArgsConstructor
    @NoArgsConstructor
    @SuperBuilder
    @Setter
    @Getter
    public static class CreateReqDto extends DefaultDto.CreateReqDto {
        private String name;
        private String username;
        private String password;

//        public User toEntity() {
//            return User.of(name, username, password);
//        }
    }

    @NoArgsConstructor @AllArgsConstructor @Builder
    @Getter @Setter
    public static class CreateResDto{
        private Long id;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @SuperBuilder
    @Setter
    @Getter
    public static class UpdateReqDto extends DefaultDto.UpdateReqDto {
        private String name;
        private String password;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class DetailResDto extends DefaultDto.DetailResDto {
        private String name;
        private String username;
        private String password;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @SuperBuilder
    @Setter
    @Getter
    public static class ListReqDto extends DefaultDto.ListReqDto {
        private String name;
    }

    /**/
    @Getter @Setter @SuperBuilder @NoArgsConstructor @AllArgsConstructor
    public static class LoginReqDto {
        private String username;
        private String password;
    }

    @Getter @Setter @SuperBuilder @NoArgsConstructor @AllArgsConstructor
    public static class LoginResDto {
        private Long   id;
        private String name;
    }

    /*ServDto*/
    @NoArgsConstructor @AllArgsConstructor @SuperBuilder @Getter @Setter
    public static class CreateServDto extends CreateReqDto{
        Long reqUserId;
        Boolean isAdmin;

        public User toEntity(){
            return User.of(getName(), getUsername(), getPassword());
        }
    }
    @NoArgsConstructor @AllArgsConstructor @SuperBuilder @Getter @Setter
    public static class UpdateServDto extends UpdateReqDto{
        Long reqUserId;
        Boolean isAdmin;
    }
    @NoArgsConstructor @AllArgsConstructor @SuperBuilder @Getter @Setter
    public static class ListServDto extends ListReqDto{
        Long reqUserId;
        Boolean isAdmin;
    }

}
