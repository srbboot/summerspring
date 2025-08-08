package com.thc.summerspring.mapper;

import com.thc.summerspring.dto.UserDto;

import java.util.List;

public interface UserMapper {
    UserDto.DetailResDto detail(Long id);
    List<UserDto.DetailResDto> list(UserDto.ListReqDto param);
}
