package com.smartithelpdesk.boot;

import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class TicketStatusController {

	private final TicketRepository tickets;

	public TicketStatusController(TicketRepository tickets) {
		this.tickets = tickets;
	}

	@PostMapping({ "/admin/tickets/{id}/start", "/app/admin/tickets/{id}/start" })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void start(@PathVariable("id") int id) {
		checkUpdated(tickets.startWork(id));
	}

	@PostMapping({ "/admin/tickets/{id}/resolve", "/app/admin/tickets/{id}/resolve" })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void resolve(@PathVariable("id") int id) {
		checkUpdated(tickets.resolve(id));
	}

	@PostMapping({ "/tickets/{id}/reopen", "/app/employee/tickets/{id}/reopen" })
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void reopen(@PathVariable("id") int id, Principal principal) {
		// Logged-in employee ka email use karke ownership check karo.
		checkUpdated(tickets.reopenOwnedTicket(id, principal.getName()));
	}

	private void checkUpdated(int updatedRows) {
		// Zero rows ka matlab requested status change apply nahi hua.
		if (updatedRows == 0) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket cannot be updated for this request.");
		}
	}
}