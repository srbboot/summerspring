package com.thc.summerspring.domain;

import com.thc.summerspring.dto.DefaultDto;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
public class Notice extends AuditingFields {

    @Column(nullable = false)
    private String title;
    @Column(nullable = true)
    private String content;

    @Column(nullable = false)
    private Long authorId;

    protected Notice(){}
    private Notice(Boolean deleted, String title, String content, Long authorId) {
        this.deleted = deleted;
        this.title = title;
        this.content = content;

        this.authorId = authorId;
    }

    public static Notice of(String title, String content, Long authorId){
        return new Notice(false, title, content, authorId);
    }

    public DefaultDto.CreateResDto toCreateResDto() {
        return DefaultDto.CreateResDto.builder().id(getId()).build();
    }
}
