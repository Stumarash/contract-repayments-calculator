package com.contact.calculator.repository;

import com.contact.calculator.model.entities.CustomerDetailsEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerDetailsRepository extends JpaRepository<CustomerDetailsEntity, Long> {

	Optional<CustomerDetailsEntity> findByEmail(String email);

}
