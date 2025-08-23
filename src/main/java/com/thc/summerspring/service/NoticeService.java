package com.thc.summerspring.service;

import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.NoticeDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface NoticeService {
    DefaultDto.CreateResDto create(NoticeDto.CreateServDto param);
    List<NoticeDto.DetailResDto> list(NoticeDto.ListReqDto param);
    NoticeDto.DetailResDto detail(Long id);
    void update(NoticeDto.UpdateReqDto param);
    void delete(Long id);
    void deleteAll(DefaultDto.DeletesReqDto param);
}
