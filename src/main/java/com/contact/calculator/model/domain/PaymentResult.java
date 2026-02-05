package com.contact.calculator.model.domain;

import lombok.*;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResult {

	private int paymentPeriods;

	private BigDecimal monthlyPayments;

	private BigDecimal total;

}
