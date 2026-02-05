package com.contact.calculator.service.user.detail;

import com.contact.calculator.model.entities.CustomerDetailsEntity;
import com.contact.calculator.model.entities.RoleEntity;
import com.contact.calculator.repository.CustomerDetailsRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Collections;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerAuthImplTest {

	@Mock
	private CustomerDetailsRepository customerDetailsRepository;

	@InjectMocks
	private CustomerAuthImpl customerAuth;

	@Test
	void loadUserByUsername_ValidUser_ReturnsUserDetails() {
		CustomerDetailsEntity entity = CustomerDetailsEntity.builder()
			.name("name")
			.surname("surname")
			.email("email@gmail.com")
			.password("password")
			.roles(Collections.singletonList(RoleEntity.builder().name("USER").build()))
			.build();

		when(customerDetailsRepository.findByEmail(any())).thenReturn(Optional.of(entity));

		UserDetails userDetails = customerAuth.loadUserByUsername("email@gmail.com");

		Assertions.assertNotNull(userDetails);
		Assertions.assertEquals("email@gmail.com", userDetails.getUsername());
		Assertions.assertEquals("password", userDetails.getPassword());
		Assertions.assertEquals(1, userDetails.getAuthorities().size());
	}

	@Test
	void loadUserByUsername_InvalidUser_ThrowsException() {
		when(customerDetailsRepository.findByEmail(any())).thenReturn(Optional.empty());

		UsernameNotFoundException exception = Assertions.assertThrows(UsernameNotFoundException.class,
				() -> customerAuth.loadUserByUsername("email@gmail.com"));

		Assertions.assertEquals("Invalid email/username or password", exception.getMessage());
	}

}