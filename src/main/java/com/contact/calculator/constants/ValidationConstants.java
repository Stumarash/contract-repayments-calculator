package com.contact.calculator.constants;

import java.math.BigDecimal;

public final class ValidationConstants {

	private ValidationConstants() {
		// Utility class - prevent instantiation
	}

	public static final BigDecimal MIN_AMOUNT = new BigDecimal("100.00");

	public static final BigDecimal MAX_AMOUNT = new BigDecimal("100000.00");

	public static final int MIN_PASSWORD_LENGTH = 8;

	public static final int MAX_PASSWORD_LENGTH = 128;

	public static final int MONTHS_PER_YEAR = 12;

	public static final int SCALE = 2;

}
