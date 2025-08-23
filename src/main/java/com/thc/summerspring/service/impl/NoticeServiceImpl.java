package com.thc.summerspring.service.impl;

import com.thc.summerspring.domain.Notice;
import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.NoticeDto;
import com.thc.summerspring.mapper.NoticeMapper;
import com.thc.summerspring.repository.NoticeRepository;
import com.thc.summerspring.service.NoticeService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class NoticeServiceImpl implements NoticeService {

    private final NoticeRepository noticeRepository;
    private final NoticeMapper noticeMapper;

    public NoticeServiceImpl(NoticeRepository noticeRepository, NoticeMapper noticeMapper) {
        this.noticeRepository = noticeRepository;
        this.noticeMapper = noticeMapper;
    }

    @Override
    public DefaultDto.CreateResDto create(NoticeDto.CreateServDto param) {
        return noticeRepository.save(param.toEntity()).toCreateResDto();
    }

    @Override
    public List<NoticeDto.DetailResDto> list(NoticeDto.ListReqDto param) {
        return detailList(noticeMapper.list(param));
    }

    @Override
    public NoticeDto.DetailResDto detail(Long id) {
        return get(id);
    }

    public List<NoticeDto.DetailResDto> detailList(List<NoticeDto.DetailResDto> list) {
        List<NoticeDto.DetailResDto> newList = new ArrayList<>();
        for(NoticeDto.DetailResDto each : list) {
            newList.add(get(each.getId()));
        }
        return newList;
    }

    public NoticeDto.DetailResDto get(Long id) {
        return noticeMapper.detail(id);
    }

    @Override
    public void update(NoticeDto.UpdateReqDto param) {
        Notice update = noticeRepository.findById(param.getId()).orElseThrow(() -> new RuntimeException(""));

        if(param.getTitle() != null) update.setTitle(param.getTitle());
        if(param.getContent() != null) update.setContent(param.getContent());
        if(param.getDeleted() != null) update.setDeleted(param.getDeleted());

        noticeRepository.save(update);
    }

    @Override
    public void delete(Long id) {
        update(NoticeDto.UpdateReqDto.builder().id(id).deleted(true).build());
    }

    @Override
    public void deleteAll(DefaultDto.DeletesReqDto param) {
        for(Long id : param.getIds()) {
            delete(id);
        }
    }
}
