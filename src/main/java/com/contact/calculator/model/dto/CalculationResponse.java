package com.contact.calculator.model.dto;

import com.contact.calculator.model.domain.PaymentResult;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CalculationResponse {

	private BigDecimal principal;

	private BigDecimal interestRate;

	private List<PaymentResult> paymentOptions;

	private Instant calculatedAt;

}
