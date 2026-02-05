package com.contact.calculator.model.entities;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true, exclude = "password")
@Entity
@Table(name = "user_details")
public class CustomerDetailsEntity extends AbstractBaseEntity implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@Column(length = 100)
	private String name;

	@Column(length = 100)
	private String surname;

	@Column(nullable = false)
	private String password;

	@Column(nullable = false, unique = true)
	private String email;

	@ManyToMany(fetch = FetchType.EAGER, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
	@JoinTable(name = "user_roles", joinColumns = { @JoinColumn(name = "user_id", referencedColumnName = "id") },
			inverseJoinColumns = { @JoinColumn(name = "role_id", referencedColumnName = "id") })
	@Builder.Default
	private List<RoleEntity> roles = new ArrayList<>();

}
