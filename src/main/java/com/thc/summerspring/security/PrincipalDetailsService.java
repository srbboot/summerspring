package com.thc.summerspring.security;

import com.thc.summerspring.domain.User;
import com.thc.summerspring.exception.NoMatchingDataException;
import com.thc.summerspring.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class PrincipalDetailsService implements UserDetailsService {
	
	private final UserRepository userRepository;
	
	public PrincipalDetailsService(UserRepository userRepository) {
		this.userRepository = userRepository;
	}
	
    /**
	 *  principalDetails 생성을 위한 함수.
	 *  username으로 user 조회, principalDetails 생성
	 */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		// 데이터베이스에서 username으로 사용자를 찾습니다.
		User user = userRepository.findByUsername(username);
		if(user == null) {
			// 사용자를 찾지 못했을 경우 예외를 던집니다.
			throw new NoMatchingDataException("username : " + username);
		}
		// 찾은 사용자 정보로 PrincipalDetails 객체를 생성하여 반환합니다.
		return new PrincipalDetails(user);
	}
	
}