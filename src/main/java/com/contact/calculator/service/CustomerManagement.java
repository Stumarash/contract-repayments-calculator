package com.contact.calculator.service;

import com.contact.calculator.model.domain.CustomerDetails;

import java.util.Optional;

public interface CustomerManagement {

	void registerUser(CustomerDetails customerDetails);

	Optional<CustomerDetails> getCustomerDetails(String username);

}
