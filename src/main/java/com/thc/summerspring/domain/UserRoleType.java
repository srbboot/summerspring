package com.thc.summerspring.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.ToString;

// User와 RoleType 사이의 Many-to-Many 관계를 해소하기 위해 사용된 조인(Join) 테이블 역할을 합니다.

@Getter
@ToString(callSuper = true)
@Table(name = "user_role_type",
		indexes = {
				@Index(name = "IDX_userroletype_createdAt", columnList = "createdAt")
				,@Index(name = "IDX_userroletype_modifiedAt", columnList = "modifiedAt")
		}
)
@Entity
public class UserRoleType extends AuditingFields {

	// @ManyToOne을 통해 User와 RoleType을 각각 참조하여, 어떤 사용자가 어떤 권한을 가지는지 매핑합니다.

	@ManyToOne
	@JoinColumn(name = "user_id")
	private User user;

	@ManyToOne
	@JoinColumn(name = "role_type_id")
	private RoleType roleType;

	protected UserRoleType(){}
	private UserRoleType(User user, RoleType roleType) {
		this.user = user;
		this.roleType = roleType;
	}

	public static UserRoleType of(User user, RoleType roleType) {
		return new UserRoleType(user, roleType);
	}
	
}