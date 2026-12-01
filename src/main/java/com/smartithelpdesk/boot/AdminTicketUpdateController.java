package com.smartithelpdesk.boot;

import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class AdminTicketUpdateController {

	private static final Set<String> PRIORITIES = Set.of("low", "medium", "high");

	private final TicketRepository tickets;

	public AdminTicketUpdateController(TicketRepository tickets) {
		this.tickets = tickets;
	}

	@PostMapping({ "/admin/tickets/{id}/priority", "/app/admin/tickets/{id}/priority" })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void updatePriority(@PathVariable("id") int id, @RequestBody PriorityRequest request) {
		// Server par bhi check karo ki priority allowed values mein se hai.
		if (request.priority() == null || !PRIORITIES.contains(request.priority())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid priority.");
		}

		if (tickets.updatePriority(id, request.priority()) == 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Priority could not be updated.");
		}
	}

	@PostMapping({ "/admin/tickets/{id}/assign", "/app/admin/tickets/{id}/assign" })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void assign(@PathVariable("id") int id, @RequestBody AssignmentRequest request) {
		if (request.assigneeEmail() == null || request.assigneeEmail().isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Assignee email is required.");
		}

		// Update tabhi hogi jab ticket aur eligible assignee dono match karein.
		if (tickets.assignTicket(id, request.assigneeEmail().strip()) == 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket could not be assigned.");
		}
	}

	public record PriorityRequest(String priority) {
	}

	public record AssignmentRequest(String assigneeEmail) {
	}
}