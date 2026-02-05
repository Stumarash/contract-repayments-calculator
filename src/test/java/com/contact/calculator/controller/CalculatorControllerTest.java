package com.contact.calculator.controller;

import com.contact.calculator.model.domain.CustomerDetails;
import com.contact.calculator.model.domain.PaymentResult;
import com.contact.calculator.service.CustomerManagement;
import com.contact.calculator.service.calculator.contract.repayments.CalculatorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({ CalculatorApiController.class, CalculatorWebController.class })
class CalculatorControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private CalculatorService calculatorService;

	@MockBean
	private CustomerManagement customerManagement;

	@Test
	@WithMockUser
	void calculateRepayments_ValidAmount_ReturnsSuccessful() throws Exception {
		BigDecimal amount = new BigDecimal("1000.00");

		List<PaymentResult> expectedResults = Arrays.asList(
				PaymentResult.builder()
					.paymentPeriods(12)
					.monthlyPayments(new BigDecimal("87.50"))
					.total(new BigDecimal("1050.00"))
					.build(),
				PaymentResult.builder()
					.paymentPeriods(24)
					.monthlyPayments(new BigDecimal("45.83"))
					.total(new BigDecimal("1099.92"))
					.build(),
				PaymentResult.builder()
					.paymentPeriods(36)
					.monthlyPayments(new BigDecimal("31.94"))
					.total(new BigDecimal("1149.84"))
					.build());

		when(calculatorService.calculatePayments(any(BigDecimal.class))).thenReturn(expectedResults);
		when(calculatorService.getInterestRate()).thenReturn(new BigDecimal("6.5"));

		mockMvc
			.perform(get("/api/v1/contracts/repayments").param("amount", amount.toString())
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.paymentOptions").isArray())
			.andExpect(jsonPath("$.paymentOptions[0].paymentPeriods").value(12))
			.andExpect(jsonPath("$.paymentOptions[0].monthlyPayments").value(87.50))
			.andExpect(jsonPath("$.principal").value(1000.00))
			.andExpect(jsonPath("$.interestRate").value(6.5));
	}

	@Test
	@WithMockUser
	void calculateRepayments_InvalidAmount_ReturnsBadRequest() throws Exception {
		when(calculatorService.calculatePayments(any(BigDecimal.class)))
			.thenThrow(new IllegalArgumentException("Amount must be greater than zero"));

		mockMvc
			.perform(get("/api/v1/contracts/repayments").param("amount", "-1000.00")
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(status().isBadRequest());
	}

	@Test
	@WithMockUser
	void registerUser_ValidUser_ReturnsSuccessful() throws Exception {
		mockMvc
			.perform(post("/register").contentType(MediaType.APPLICATION_FORM_URLENCODED)
				.param("email", "test@example.com")
				.param("name", "Test User")
				.param("password", "password123")
				.with(SecurityMockMvcRequestPostProcessors.csrf()))
			.andExpect(status().isOk());
	}

}
