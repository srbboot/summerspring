package com.thc.summerspring.service.impl;

import com.thc.summerspring.domain.User;
import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.UserDto;
import com.thc.summerspring.mapper.UserMapper;
import com.thc.summerspring.repository.UserRepository;
import com.thc.summerspring.service.UserService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    public DefaultDto.CreateResDto create(UserDto.CreateReqDto param) {
        return userRepository.save(param.toEntity()).toCreateResDto();
    }

    @Override
    public List<UserDto.DetailResDto> list(UserDto.ListReqDto param) {
        return detailList(userMapper.list(param));
    }

    @Override
    public UserDto.DetailResDto detail(Long id) {
        return get(id);
    }

    public List<UserDto.DetailResDto> detailList(List<UserDto.DetailResDto> list) {
        List<UserDto.DetailResDto> newList = new ArrayList<>();
        for(UserDto.DetailResDto each : list) {
            newList.add(get(each.getId()));
        }
        return newList;
    }

    public UserDto.DetailResDto get(Long id) {
        return userMapper.detail(id);
    }

    @Override
    public void update(UserDto.UpdateReqDto param) {
        User update = userRepository.findById(param.getId()).orElseThrow(() -> new RuntimeException(""));


        if(param.getName() != null) update.setName(param.getName());
        if(param.getPassword() != null) update.setPassword(param.getPassword());
        if(param.getDeleted() != null) update.setDeleted(param.getDeleted());

        userRepository.save(update);
    }

    @Override
    public void delete(Long id) {
        update(UserDto.UpdateReqDto.builder().id(id).deleted(true).build());
    }

    @Override
    public void deleteAll(DefaultDto.DeletesReqDto param) {
        for(Long id : param.getIds()) {
            delete(id);
        }
    }

    /**/

    @Override
    public UserDto.LoginResDto login(UserDto.LoginReqDto param) {
        User user = userRepository.findByUserIdAndPassword(param.getUserId(), param.getPassword()).orElseThrow(() -> new RuntimeException("아이디와 비밀번호 일치 X"));
        return user.toLoginResDto();
    }
}
