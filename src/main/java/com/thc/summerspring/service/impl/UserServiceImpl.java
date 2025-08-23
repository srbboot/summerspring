package com.thc.summerspring.service.impl;

import com.thc.summerspring.domain.RoleType;
import com.thc.summerspring.domain.User;
import com.thc.summerspring.domain.UserRoleType;
import com.thc.summerspring.dto.DefaultDto;
import com.thc.summerspring.dto.UserDto;
import com.thc.summerspring.mapper.UserMapper;
import com.thc.summerspring.repository.RoleTypeRepository;
import com.thc.summerspring.repository.UserRepository;
import com.thc.summerspring.repository.UserRoleTypeRepository;
import com.thc.summerspring.service.UserService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.naming.NoPermissionException;
import java.util.ArrayList;
import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final BCryptPasswordEncoder bCryptPasswordEncoder;
    private final RoleTypeRepository roleTypeRepository;
    private final UserRoleTypeRepository userRoleTypeRepository;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper, BCryptPasswordEncoder bCryptPasswordEncoder, RoleTypeRepository roleTypeRepository, UserRoleTypeRepository userRoleTypeRepository) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.bCryptPasswordEncoder = bCryptPasswordEncoder;
        this.roleTypeRepository = roleTypeRepository;
        this.userRoleTypeRepository = userRoleTypeRepository;
    }

//    @Override
//    public DefaultDto.CreateResDto create(UserDto.CreateReqDto param) {
//        return userRepository.save(param.toEntity()).toCreateResDto();
//    }


    @Override
    public UserDto.CreateResDto create(UserDto.CreateServDto param) {
//        if(!param.getIsAdmin()){ throw new NoPermissionException("no auth"); }

        User user = userRepository.findByUsername(param.getUsername());
        if(user != null){
            //아이디가 중복이라는 뜻!
            //throw new RuntimeException("id duplicated");
            return UserDto.CreateResDto.builder().id((long)-100).build();
        }
        param.setPassword(bCryptPasswordEncoder.encode(param.getPassword()));

        User newUser = userRepository.save(param.toEntity());

        //권한은 그냥 ROLE_USER 로 강제 저장함!(임시코드)
        RoleType roleType = roleTypeRepository.findByTypeName("ROLE_USER");
        if(roleType == null){
            roleType = new RoleType();
            roleType.setId("user");
            roleType.setTypeName("ROLE_USER");
            roleTypeRepository.save(roleType);
        }

        UserRoleType userRoleType = UserRoleType.of(newUser, roleType);
        userRoleTypeRepository.save(userRoleType);

        return newUser.toCreateResDto();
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
        User user = userRepository.findByUsernameAndPassword(param.getUsername(), param.getPassword()).orElseThrow(() -> new RuntimeException("아이디와 비밀번호 일치 X"));
        return user.toLoginResDto();
    }
}
