package com.contact.calculator.service.calculator.contract.repayments;

import com.contact.calculator.configs.CalculatorProperties;
import com.contact.calculator.constants.ValidationConstants;
import com.contact.calculator.model.domain.PaymentResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CalculatorService {

	private static final MathContext MATH_CONTEXT = new MathContext(15, RoundingMode.HALF_UP);

	private static final BigDecimal HUNDRED = new BigDecimal("100");

	private static final BigDecimal TWELVE = new BigDecimal("12");

	private final CalculatorProperties calculatorProperties;

	public List<PaymentResult> calculatePayments(BigDecimal amount) {
		validateAmount(amount);

		List<PaymentResult> results = new ArrayList<>();
		for (int months : calculatorProperties.getPaymentPeriods()) {
			BigDecimal monthlyPayment = calculateMonthlyPayment(amount, months);
			BigDecimal total = monthlyPayment.multiply(BigDecimal.valueOf(months));
			results.add(PaymentResult.builder()
				.paymentPeriods(months)
				.monthlyPayments(monthlyPayment.setScale(ValidationConstants.SCALE, RoundingMode.HALF_UP))
				.total(total.setScale(ValidationConstants.SCALE, RoundingMode.HALF_UP))
				.build());
		}
		return results;
	}

	public BigDecimal getInterestRate() {
		return calculatorProperties.getInterestRate();
	}

	private void validateAmount(BigDecimal amount) {
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("Amount must be greater than zero");
		}
	}

	private BigDecimal calculateMonthlyPayment(BigDecimal principal, int months) {
		BigDecimal monthlyInterestRate = calculatorProperties.getInterestRate()
			.divide(HUNDRED, MATH_CONTEXT)
			.divide(TWELVE, MATH_CONTEXT);

		BigDecimal onePlusRate = BigDecimal.ONE.add(monthlyInterestRate);
		BigDecimal compoundFactor = onePlusRate.pow(months, MATH_CONTEXT);

		BigDecimal numerator = principal.multiply(monthlyInterestRate, MATH_CONTEXT).multiply(compoundFactor,
				MATH_CONTEXT);
		BigDecimal denominator = compoundFactor.subtract(BigDecimal.ONE);

		return numerator.divide(denominator, MATH_CONTEXT);
	}

}