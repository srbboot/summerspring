package com.thc.summerspring.controller;

import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.NoticeDto;
import com.thc.summerspring.security.PrincipalDetails;
import com.thc.summerspring.service.NoticeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/notice")
@RestController
public class NoticeRestController {

    private final NoticeService noticeService;

    public NoticeRestController(NoticeService noticeService) {
        this.noticeService = noticeService;
    }

    // PrincipalDetails를 통해 로그인한 사용자 정보를 가져옵니다.
    public Long getReqUserId(PrincipalDetails principalDetails){
        Long reqUserId = null;
        if(principalDetails != null){
            reqUserId = principalDetails.getUser().getId();
        }
        return reqUserId;
    }

    // 공지사항 생성은 'USER' 권한이 있는 사용자만 가능합니다.
    @PreAuthorize("hasRole('USER')")
    @PostMapping("")
    public ResponseEntity<DefaultDto.CreateResDto> create(@RequestBody NoticeDto.CreateReqDto param, @AuthenticationPrincipal PrincipalDetails principalDetails) {
        Long authorId = getReqUserId(principalDetails);
        if (authorId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        // NoticeDto.CreateReqDto에 authorId를 설정합니다.
        NoticeDto.CreateServDto newParam = NoticeDto.CreateServDto.builder()
                .title(param.getTitle())
                .content(param.getContent())
                .reqUserId(authorId) // 로그인한 사용자의 ID를 작성자로 설정
                .build();
        return ResponseEntity.ok(noticeService.create(newParam));
    }
//    @PostMapping("")
//    public ResponseEntity<DefaultDto.CreateResDto> create(@RequestBody NoticeDto.CreateReqDto param) {
//        return ResponseEntity.ok(noticeService.create(param));
//    }

    // ... (업데이트, 삭제, 조회 등 다른 메서드들도 필요에 따라 권한 설정)
    @PreAuthorize("hasRole('USER')")
    @PutMapping("")
    public ResponseEntity<Void> update(@RequestBody NoticeDto.UpdateReqDto param) {
        noticeService.update(param);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("hasRole('USER')")
    @DeleteMapping("")
    public ResponseEntity<Void> delete(@RequestBody NoticeDto.UpdateReqDto param, @AuthenticationPrincipal PrincipalDetails principalDetails) {
        noticeService.delete(param.getId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/list")
    public ResponseEntity<Void> deletes(@RequestBody DefaultDto.DeletesReqDto param, @AuthenticationPrincipal PrincipalDetails principalDetails){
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
