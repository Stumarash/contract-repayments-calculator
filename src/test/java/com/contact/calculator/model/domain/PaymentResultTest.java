package com.contact.calculator.model.domain;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class PaymentResultTest {

	@Test
	void constructor_ValidInput_CreatesObject() {
		int months = 12;
		BigDecimal payment = new BigDecimal("100.00");
		BigDecimal total = new BigDecimal("1200.00");

		PaymentResult result = PaymentResult.builder()
			.paymentPeriods(months)
			.monthlyPayments(payment)
			.total(total)
			.build();

		assertEquals(months, result.getPaymentPeriods());
		assertEquals(payment, result.getMonthlyPayments());
		assertEquals(total, result.getTotal());
	}

	@Test
	void builder_CreatesValidObject() {
		PaymentResult result = PaymentResult.builder()
			.paymentPeriods(24)
			.monthlyPayments(new BigDecimal("50.00"))
			.total(new BigDecimal("1200.00"))
			.build();

		assertNotNull(result);
		assertEquals(24, result.getPaymentPeriods());
	}

}