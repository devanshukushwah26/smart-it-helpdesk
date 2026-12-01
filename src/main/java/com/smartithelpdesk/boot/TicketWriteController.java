package com.smartithelpdesk.boot;

import java.security.Principal;
import java.util.Map;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TicketWriteController {

	private final TicketWriteService service;

	public TicketWriteController(TicketWriteService service) {
		this.service = service;
	}

	@GetMapping("/csrf")
	public Map<String, String> csrf(CsrfToken csrfToken) {
		// Client isi header name aur token ko POST request mein bhejega.
		return Map.of("headerName", csrfToken.getHeaderName(), "token", csrfToken.getToken());
	}

	@PostMapping({ "/tickets", "/app/employee/tickets" })
	@ResponseStatus(HttpStatus.CREATED)
	public CreatedTicket create(@RequestBody CreateTicket request, Principal principal) {
		return service.create(request, principal.getName());
	}

	public record CreateTicket(String subject, String description, String category, String priority) {
	}

	public record CreatedTicket(Integer id, String status) {
	}
}

@Service
class TicketWriteService {

	private static final Set<String> CATEGORIES = Set.of("hardware", "network", "software", "accountAccess");
	private static final Set<String> PRIORITIES = Set.of("low", "medium", "high");

	private final TicketRepository tickets;
	private final UserAccountRepository users;

	TicketWriteService(TicketRepository tickets, UserAccountRepository users) {
		this.tickets = tickets;
		this.users = users;
	}

	@Transactional
	public TicketWriteController.CreatedTicket create(TicketWriteController.CreateTicket request,
			String employeeEmail) {

		String subject = request.subject() == null ? "" : request.subject().strip();
		String description = request.description() == null ? "" : request.description().strip();

		if (subject.isEmpty() || subject.length() > 200 || description.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Subject must be 1–200 characters and description is required.");
		}

		if (request.category() == null || !CATEGORIES.contains(request.category()) || request.priority() == null
				|| !PRIORITIES.contains(request.priority())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid category or priority.");
		}

		// Ticket ka owner authenticated account se resolve karo.
		UserAccount employee = users.findByEmail(employeeEmail)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

		Ticket ticket = tickets
				.save(new Ticket(subject, description, request.category(), request.priority(), employee));

		return new TicketWriteController.CreatedTicket(ticket.getId(), ticket.getStatus());
	}
}