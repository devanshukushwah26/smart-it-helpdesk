package com.smartithelpdesk.boot;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class BrowserHomeController {

	private final TicketRepository ticketRepository;

	public BrowserHomeController(TicketRepository ticketRepository) {
		this.ticketRepository = ticketRepository;
	}

	@GetMapping("/app")
	public String home(Authentication authentication) {
		boolean isAdmin = authentication.getAuthorities().stream()
				.anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));

		return isAdmin ? "redirect:/app/admin" : "redirect:/app/employee";
	}

	@GetMapping("/app/employee")
	public String employeeHome(Authentication authentication, Model model) {
		// Signed-in employee ke hi tickets load karo.
		String email = authentication.getName();

		model.addAttribute("heading", "Employee Dashboard");
		model.addAttribute("email", email);
		model.addAttribute("tickets", ticketRepository.findByRaisedBy_EmailOrderByIdDesc(email));

		return "dashboard";
	}

	@GetMapping("/app/admin")
	public String adminHome(@RequestParam(name = "keyword", defaultValue = "") String keyword,
			@RequestParam(name = "status", defaultValue = "") String status, Authentication authentication,
			Model model) {

		String searchText = keyword.strip();

		// Applied filters ko form mein dikhane ke liye model mein bhi rakho.
		model.addAttribute("email", authentication.getName());
		model.addAttribute("keyword", searchText);
		model.addAttribute("status", status);
		model.addAttribute("tickets", ticketRepository.searchAdminTickets(searchText, status));

		return "admin-tickets";
	}
}