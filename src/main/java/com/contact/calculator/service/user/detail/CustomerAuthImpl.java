package com.contact.calculator.service.user.detail;

import com.contact.calculator.model.entities.CustomerDetailsEntity;
import com.contact.calculator.repository.CustomerDetailsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@Primary
@RequiredArgsConstructor
public class CustomerAuthImpl implements UserDetailsService {

	private final CustomerDetailsRepository customerDetailsRepository;

	/**
	 * Locates the user based on the username.
	 * @param username the username identifying the user whose data is required.
	 * @return a fully populated user record (never {@code null})
	 * @throws UsernameNotFoundException if the user could not be found or the user has no
	 * GrantedAuthority
	 */
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		return customerDetailsRepository.findByEmail(username)
			.map(this::mapToUserDetails)
			.orElseThrow(() -> new UsernameNotFoundException("Invalid email/username or password"));
	}

	private UserDetails mapToUserDetails(CustomerDetailsEntity entity) {
		return new org.springframework.security.core.userdetails.User(entity.getEmail(), entity.getPassword(),
				entity.getRoles().stream().map(role -> new SimpleGrantedAuthority(role.getName())).toList());
	}

}
