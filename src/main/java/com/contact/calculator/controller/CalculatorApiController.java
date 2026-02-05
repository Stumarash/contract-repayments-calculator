package com.contact.calculator.controller;

import com.contact.calculator.exception.EmailAlreadyExistsException;
import com.contact.calculator.model.domain.CustomerDetails;
import com.contact.calculator.model.domain.PaymentResult;
import com.contact.calculator.model.dto.CalculationResponse;
import com.contact.calculator.service.CustomerManagement;
import com.contact.calculator.service.calculator.contract.repayments.CalculatorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Slf4j
@Tag(name = "Contract Repayments Calculator API",
		description = "REST API endpoints for device contract repayment calculations")
@RestController
@RequestMapping("/api/v1/contracts")
@RequiredArgsConstructor
@Validated
public class CalculatorApiController {

	private final CustomerManagement customerManagement;

	private final CalculatorService calculatorService;

	@Operation(summary = "Calculate repayments",
			description = "Calculate monthly repayments for different contract periods")
	@ApiResponse(responseCode = "200", description = "Repayments calculated successfully")
	@ApiResponse(responseCode = "400", description = "Invalid amount provided")
	@GetMapping("/repayments")
	public ResponseEntity<CalculationResponse> calculateRepayments(
			@Parameter(description = "Device amount", example = "1000.00") @RequestParam @DecimalMin(value = "0.01",
					message = "Amount must be greater than 0") BigDecimal amount) {

		log.info("Calculating repayments for amount: {}", amount);
		List<PaymentResult> results = calculatorService.calculatePayments(amount);

		CalculationResponse response = CalculationResponse.builder()
			.principal(amount)
			.interestRate(calculatorService.getInterestRate())
			.paymentOptions(results)
			.calculatedAt(Instant.now())
			.build();

		return ResponseEntity.ok(response);
	}

	@Operation(summary = "Register user via API", description = "Register a new user in the system via REST API")
	@ApiResponse(responseCode = "201", description = "User registered successfully")
	@ApiResponse(responseCode = "400", description = "Invalid user data")
	@ApiResponse(responseCode = "409", description = "Email already exists")
	@PostMapping("/register")
	public ResponseEntity<String> registerUserApi(@Valid @RequestBody CustomerDetails customerDetails) {
		log.info("Registering new user via API with email: {}", customerDetails.getEmail());

		try {
			customerManagement.registerUser(customerDetails);
			return ResponseEntity.status(HttpStatus.CREATED).body("User registered successfully");
		}
		catch (EmailAlreadyExistsException e) {
			log.warn("Registration failed - email already exists: {}", customerDetails.getEmail());
			return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
		}
	}

}
