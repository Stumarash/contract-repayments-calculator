package com.contact.calculator.controller;

import com.contact.calculator.exception.EmailAlreadyExistsException;
import com.contact.calculator.model.domain.CustomerDetails;
import com.contact.calculator.model.domain.PaymentResult;
import com.contact.calculator.service.CustomerManagement;
import com.contact.calculator.service.calculator.contract.repayments.CalculatorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class CalculatorWebController {

	private final CustomerManagement customerManagement;

	private final CalculatorService calculatorService;

	@GetMapping("/")
	public String redirectToCalculator() {
		return "redirect:/calculator";
	}

	@GetMapping("/calculator")
	public String showCalculator(Model model) {
		model.addAttribute("interestRate", calculatorService.getInterestRate());
		return "index";
	}

	@GetMapping("/login")
	public String showLogin() {
		return "login";
	}

	@GetMapping("/register")
	public String showRegister(Model model) {
		model.addAttribute("customerDetails", new CustomerDetails());
		return "register";
	}

	@GetMapping("/calculate")
	public String calculateResults(@RequestParam BigDecimal amount, Model model) {
		try {
			if (amount.compareTo(BigDecimal.ZERO) <= 0) {
				model.addAttribute("error", "Amount must be greater than zero");
				return "index";
			}

			List<PaymentResult> results = calculatorService.calculatePayments(amount);
			model.addAttribute("deviceDetailsResults", results);
			model.addAttribute("amount", amount);
			model.addAttribute("interestRate", calculatorService.getInterestRate());
			return "results";
		}
		catch (IllegalArgumentException e) {
			log.warn("Invalid amount provided: {}", amount);
			model.addAttribute("error", e.getMessage());
			return "index";
		}
	}

	@PostMapping("/register")
	public String registerUser(@Valid @ModelAttribute("customerDetails") CustomerDetails customerDetails,
			BindingResult bindingResult, Model model) {
		if (bindingResult.hasErrors()) {
			return "register";
		}

		try {
			customerManagement.registerUser(customerDetails);
			model.addAttribute("success", "Registration successful! Please login.");
			return "login";
		}
		catch (EmailAlreadyExistsException e) {
			log.warn("Registration failed - email already exists: {}", customerDetails.getEmail());
			model.addAttribute("error", "Email already registered");
			return "register";
		}
	}

}
