package com.thc.summerspring.dto;

import com.thc.summerspring.domain.Notice;
import com.thc.summerspring.domain.User;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

public class NoticeDto {

    @AllArgsConstructor
    @NoArgsConstructor
    @SuperBuilder
    @Setter
    @Getter
    public static class CreateReqDto extends DefaultDto.CreateReqDto {
        private String title;
        private String content;
        private Long authorId;

        public Notice toEntity() {
            return Notice.of(title, content, authorId);
        }
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @SuperBuilder
    @Setter
    @Getter
    public static class UpdateReqDto extends DefaultDto.UpdateReqDto {
        private String title;
        private String content;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Setter
    @Getter
    public static class DetailResDto extends DefaultDto.DetailResDto {
        private String title;
        private String content;

        private Long authorId;
        private String authorName;
    }

    @AllArgsConstructor
    @NoArgsConstructor
    @SuperBuilder
    @Setter
    @Getter
    public static class ListReqDto extends DefaultDto.ListReqDto {
        private String title;
    }

    /*ServDto*/
    @NoArgsConstructor @AllArgsConstructor @SuperBuilder @Getter @Setter
    public static class CreateServDto extends NoticeDto.CreateReqDto {
        Long reqUserId;
        Boolean isAdmin;

        public Notice toEntity() {return Notice.of(getTitle(), getContent(), getAuthorId());}
    }
    @NoArgsConstructor @AllArgsConstructor @SuperBuilder @Getter @Setter
    public static class UpdateServDto extends NoticeDto.UpdateReqDto {
        Long reqUserId;
        Boolean isAdmin;
    }
    @NoArgsConstructor @AllArgsConstructor @SuperBuilder @Getter @Setter
    public static class ListServDto extends NoticeDto.ListReqDto {
        Long reqUserId;
        Boolean isAdmin;
    }

}
