package com.thc.summerspring.controller;

import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.NoticeDto;
import com.thc.summerspring.service.NoticeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/notice")
@RestController
public class NoticeRestController {

    private final NoticeService noticeService;

    public NoticeRestController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    @PostMapping("")
    public ResponseEntity<DefaultDto.CreateResDto> create(@RequestBody NoticeDto.CreateReqDto param) {
        return ResponseEntity.ok(noticeService.create(param));
    }

    @PutMapping("")
    public ResponseEntity<Void> update(@RequestBody NoticeDto.UpdateReqDto param) {
        noticeService.update(param);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("")
    public ResponseEntity<Void> delete(@RequestBody NoticeDto.UpdateReqDto param) {
        noticeService.delete(param.getId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/list")
    public ResponseEntity<Void> deletes(@RequestBody DefaultDto.DeletesReqDto param){
        noticeService.deleteAll(param);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/detail")
    public ResponseEntity<NoticeDto.DetailResDto> detail(@RequestParam Long id){
        return ResponseEntity.ok(noticeService.detail(id));
    }
    @GetMapping("/list")
    public ResponseEntity<List<NoticeDto.DetailResDto>> list(NoticeDto.ListReqDto param){
        return ResponseEntity.ok(noticeService.list(param));
    }
}
