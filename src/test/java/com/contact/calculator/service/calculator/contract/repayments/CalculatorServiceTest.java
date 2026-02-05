package com.contact.calculator.service.calculator.contract.repayments;

import com.contact.calculator.configs.CalculatorProperties;
import com.contact.calculator.model.domain.PaymentResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CalculatorServiceTest {

	private CalculatorService calculatorService;

	private CalculatorProperties calculatorProperties;

	@BeforeEach
	void setUp() {
		calculatorProperties = new CalculatorProperties();
		calculatorService = new CalculatorService(calculatorProperties);
	}

	@Test
	void calculatePayments_ValidAmount_ReturnsCorrectCalculations() {
		BigDecimal amount = new BigDecimal("1000.00");

		List<PaymentResult> results = calculatorService.calculatePayments(amount);

		assertNotNull(results);
		assertEquals(3, results.size());

		assertEquals(12, results.get(0).getPaymentPeriods());
		assertEquals(24, results.get(1).getPaymentPeriods());
		assertEquals(36, results.get(2).getPaymentPeriods());

		results.forEach(result -> {
			assertTrue(result.getMonthlyPayments().compareTo(BigDecimal.ZERO) > 0);
			assertTrue(result.getMonthlyPayments().compareTo(amount) < 0);
		});
	}

	@Test
	void calculatePayments_ZeroAmount_ThrowsException() {
		BigDecimal amount = BigDecimal.ZERO;

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> calculatorService.calculatePayments(amount),
				"Expected calculatePayments to throw IllegalArgumentException for zero amount");

		assertEquals("Amount must be greater than zero", exception.getMessage());
	}

	@ParameterizedTest
	@ValueSource(doubles = { -1.0, -100.0, -1000.0 })
	void calculatePayments_NegativeAmount_ThrowsException(double negativeAmount) {
		BigDecimal amount = BigDecimal.valueOf(negativeAmount);

		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> calculatorService.calculatePayments(amount),
				"Expected calculatePayments to throw IllegalArgumentException for negative amount");

		assertEquals("Amount must be greater than zero", exception.getMessage());
	}

	@Test
	void calculatePayments_NullAmount_ThrowsException() {
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> calculatorService.calculatePayments(null),
				"Expected calculatePayments to throw IllegalArgumentException for null amount");

		assertEquals("Amount must be greater than zero", exception.getMessage());
	}

	@Test
	void calculatePayments_ValidAmount_VerifyPaymentCalculations() {
		BigDecimal amount = new BigDecimal("1000.00");

		List<PaymentResult> results = calculatorService.calculatePayments(amount);

		PaymentResult twelveMonths = results.get(0);
		PaymentResult twentyFourMonths = results.get(1);
		PaymentResult thirtySixMonths = results.get(2);

		assertEquals(12, twelveMonths.getPaymentPeriods());
		assertNotNull(twelveMonths.getMonthlyPayments());
		assertTrue(twelveMonths.getMonthlyPayments().compareTo(BigDecimal.ZERO) > 0);

		assertEquals(24, twentyFourMonths.getPaymentPeriods());
		assertNotNull(twentyFourMonths.getMonthlyPayments());

		assertEquals(36, thirtySixMonths.getPaymentPeriods());
		assertNotNull(thirtySixMonths.getMonthlyPayments());
	}

	@Test
	void getInterestRate_ReturnsConfiguredRate() {
		BigDecimal interestRate = calculatorService.getInterestRate();

		assertNotNull(interestRate);
		assertEquals(new BigDecimal("6.5"), interestRate);
	}

}