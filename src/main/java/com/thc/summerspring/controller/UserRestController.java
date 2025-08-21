package com.thc.summerspring.controller;

import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.UserDto;
import com.thc.summerspring.security.PrincipalDetails;
import com.thc.summerspring.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/api/user")
@RestController
public class UserRestController {

    private final UserService userService;

    public UserRestController(UserService userService) {
        this.userService = userService;
    }

    // 회원가입은 인증 없이 접근 가능하도록 permitAll 설정
    @PreAuthorize("permitAll()")
    @PostMapping("")
    public ResponseEntity<UserDto.CreateResDto> create(@RequestBody UserDto.CreateReqDto param) {
//        return ResponseEntity.ok(userService.create(param));
        UserDto.CreateServDto newParam = (UserDto.CreateServDto) UserDto.CreateServDto.builder().reqUserId(null).isAdmin(true).build().afterBuild(param);
        return ResponseEntity.ok(userService.create(newParam));
    }

    @PreAuthorize("permitAll()")
    @PostMapping("/signup")
    public ResponseEntity<UserDto.CreateResDto> signup(@RequestBody UserDto.CreateReqDto param) throws Exception {
        UserDto.CreateServDto newParam = (UserDto.CreateServDto) UserDto.CreateServDto.builder().reqUserId(null).isAdmin(true).build().afterBuild(param);
        return ResponseEntity.ok(userService.create(newParam));
    }

//    @PutMapping("")
//    public ResponseEntity<Void> update(@RequestBody UserDto.UpdateReqDto param) {
//        userService.update(param);
//        return ResponseEntity.ok().build();
//    }
    // 인증된 사용자(USER)만 접근 가능
    @PreAuthorize("hasRole('USER')")
    @PutMapping("")
    public ResponseEntity<Void> update(@RequestBody UserDto.UpdateReqDto params, @AuthenticationPrincipal PrincipalDetails principalDetails) {
        Long reqUserId = getReqUserId(principalDetails);
        UserDto.UpdateServDto newParam = (UserDto.UpdateServDto) UserDto.UpdateServDto.builder().reqUserId(reqUserId).build().afterBuild(params);
        userService.update(newParam);
        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @DeleteMapping("")
    public ResponseEntity<Void> delete(@RequestBody UserDto.UpdateReqDto param) {
        userService.delete(param.getId());
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/list")
    public ResponseEntity<Void> deletes(@RequestBody DefaultDto.DeletesReqDto param){
        userService.deleteAll(param);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/detail")
    public ResponseEntity<UserDto.DetailResDto> detail(@RequestParam Long id){
        return ResponseEntity.ok(userService.detail(id));
    }
    @GetMapping("/list")
    public ResponseEntity<List<UserDto.DetailResDto>> list(UserDto.ListReqDto param){
        return ResponseEntity.ok(userService.list(param));
    }

    /**/// security 적용 전 login
    @PostMapping("/login")
    public ResponseEntity<UserDto.LoginResDto> login(@RequestBody UserDto.LoginReqDto param){
        return ResponseEntity.ok(userService.login(param));
    }

    /**/
    public Long getReqUserId(PrincipalDetails principalDetails){
        Long reqUserId = null;
        if(principalDetails != null){ reqUserId = principalDetails.getUser().getId(); }
        return reqUserId;
    }
}
