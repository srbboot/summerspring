package com.thc.summerspring.service;

import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.UserDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface UserService {
    DefaultDto.CreateResDto create(UserDto.CreateReqDto param);
    List<UserDto.DetailResDto> list(UserDto.ListReqDto param);
    UserDto.DetailResDto detail(Long id);
    void update(UserDto.UpdateReqDto param);
    void delete(Long id);
    void deleteAll(DefaultDto.DeletesReqDto param);

    /**/// security 적용 전 login
    UserDto.LoginResDto login(UserDto.LoginReqDto param);
}
