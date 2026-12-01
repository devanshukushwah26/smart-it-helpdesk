package com.smartithelpdesk.boot;

import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BrowserRegistrationController {

	private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s.]+(?:\\.[^@\\s.]+)+");

	private final JdbcTemplate jdbc;
	private final PasswordEncoder passwordEncoder;

	public BrowserRegistrationController(JdbcTemplate jdbc, PasswordEncoder passwordEncoder) {
		this.jdbc = jdbc;
		this.passwordEncoder = passwordEncoder;
	}

	@GetMapping("/register")
	public String showRegistration() {
		return "register";
	}

	@PostMapping("/register")
	public String register(@RequestParam(name = "fullName", defaultValue = "") String fullName,
			@RequestParam(name = "email", defaultValue = "") String email,
			@RequestParam(name = "password", defaultValue = "") String password, Model model,
			RedirectAttributes redirectAttributes) {
		String name = fullName.strip();
		String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
		model.addAttribute("fullName", name);
		model.addAttribute("email", normalizedEmail);

		if (name.isEmpty() || name.length() > 100 || normalizedEmail.length() > 255
				|| !EMAIL.matcher(normalizedEmail).matches() || password.isBlank() || password.length() < 8
				|| password.length() > 128) {
			model.addAttribute("error", "Enter a name, a valid email, and a password of 8–128 characters.");
			return "register";
		}

		try {
			// Reuse the existing login encoder and assign the employee role on the server.
			jdbc.update("""
					INSERT INTO users (full_name, email, password_hash, role)
					VALUES (?, ?, ?, 'EMPLOYEE')
					""", name, normalizedEmail, passwordEncoder.encode(password));
		} catch (DuplicateKeyException exception) {
			model.addAttribute("error", "Registration could not be completed. Try a different email or sign in.");
			return "register";
		}

		// Refreshing the success page won't repeat the INSERT.
		redirectAttributes.addFlashAttribute("registered", true);
		return "redirect:/register";
	}
}
