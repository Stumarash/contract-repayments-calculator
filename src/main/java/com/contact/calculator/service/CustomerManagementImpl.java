package com.contact.calculator.service;

import com.contact.calculator.exception.EmailAlreadyExistsException;
import com.contact.calculator.model.domain.CustomerDetails;
import com.contact.calculator.model.entities.CustomerDetailsEntity;
import com.contact.calculator.model.entities.RoleEntity;
import com.contact.calculator.model.mapper.UserDetailsMapper;
import com.contact.calculator.repository.CustomerDetailsRepository;
import com.contact.calculator.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CustomerManagementImpl implements CustomerManagement {

	private final CustomerDetailsRepository customerDetailsRepository;

	private final UserDetailsMapper userDetailsMapper;

	private final PasswordEncoder passwordEncoder;

	private final RoleRepository roleRepository;

	@Override
	@Transactional
	public void registerUser(CustomerDetails customerDetails) {
		log.info("Registering customer with email: {}", customerDetails.getEmail());

		if (customerDetailsRepository.findByEmail(customerDetails.getEmail()).isPresent()) {
			throw new EmailAlreadyExistsException("Email already registered: " + customerDetails.getEmail());
		}

		var customerDetailsEntity = userDetailsMapper.map(customerDetails);
		customerDetailsEntity.setPassword(passwordEncoder.encode(customerDetails.getPassword()));
		RoleEntity roleEntity = roleRepository.findByName("USER")
			.orElseGet(this::createDefaultUserRole);

		customerDetailsEntity.setRoles(Collections.singletonList(roleEntity));

		try {
			customerDetailsRepository.save(customerDetailsEntity);
			log.info("Customer registered successfully with email: {}", customerDetails.getEmail());
		}
		catch (DataIntegrityViolationException e) {
			log.warn("Failed to register customer - email already exists: {}", customerDetails.getEmail());
			throw new EmailAlreadyExistsException("Email already registered: " + customerDetails.getEmail());
		}
	}

	@Override
	@Transactional(readOnly = true)
	public Optional<CustomerDetails> getCustomerDetails(String username) {
		log.debug("Retrieving customer details for: {}", username);
		return customerDetailsRepository.findByEmail(username).map(userDetailsMapper::map);
	}

	private RoleEntity createDefaultUserRole() {
		RoleEntity role = new RoleEntity();
		role.setName("USER");
		return roleRepository.save(role);
	}

}
