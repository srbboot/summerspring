package com.thc.summerspring.domain;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table(name = "roleType")
@Entity
public class RoleType {

	@Id
	@Column(length = 32, columnDefinition = "CHAR(32)")
	private String id;

	// typeName 필드가 실제 권한 이름을 저장합니다. Spring Security의 규칙에 따라 ROLE_ 접두사를 붙여서 사용합니다.
	@Column(length = 191, nullable = false, unique = true)
	private String typeName;

	// @OneToMany를 통해 UserRoleType과의 1:N 관계를 맺고 있습니다. 하나의 Role이 여러 UserRoleType에 속할 수 있음을 의미합니다.
	@Builder.Default
	@OneToMany(mappedBy = "roleType", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
	private List<UserRoleType> userRoleType = new ArrayList<>();

	public static RoleType of(String id, String typeName) {
		return new RoleType(id, typeName, null);
	}

}