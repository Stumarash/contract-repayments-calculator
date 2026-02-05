package com.contact.calculator.configs;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@Validated
@Configuration
@ConfigurationProperties(prefix = "app.calculator")
public class CalculatorProperties {

	@Positive(message = "Interest rate must be positive")
	private BigDecimal interestRate = new BigDecimal("6.5");

	@NotEmpty(message = "At least one payment period must be configured")
	private List<Integer> paymentPeriods = List.of(12, 24, 36);

}
