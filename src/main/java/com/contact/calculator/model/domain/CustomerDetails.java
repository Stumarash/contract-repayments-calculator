package com.contact.calculator.model.domain;

import com.contact.calculator.constants.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

@Builder
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDetails extends AbstractBaseDomain implements Serializable {

	@Serial
	private static final long serialVersionUID = 1L;

	@NotBlank(message = "Name is required")
	@Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
	private String name;

	@Size(max = 100, message = "Surname must not exceed 100 characters")
	private String surname;

	@NotBlank(message = "Password is required")
	@Size(min = ValidationConstants.MIN_PASSWORD_LENGTH, max = ValidationConstants.MAX_PASSWORD_LENGTH,
			message = "Password must be between 8 and 128 characters")
	private String password;

	@Email(message = "Please provide a valid email")
	@NotBlank(message = "Email is required")
	private String email;

}
