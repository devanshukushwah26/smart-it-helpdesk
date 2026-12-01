package com.smartithelpdesk.boot;

import java.security.Principal;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketReadController {

	private final TicketRepository repository;

	public TicketReadController(TicketRepository repository) {
		this.repository = repository;
	}

	@GetMapping("/tickets/mine")
	public List<TicketRepository.TicketRow> myTickets(Principal principal) {
		return repository.findByRaisedBy_EmailOrderByIdDesc(principal.getName());
	}

	@GetMapping("/admin/tickets")
	public List<TicketRepository.AdminTicketRow> allTickets(
			@RequestParam(name = "keyword", defaultValue = "") String keyword,
			@RequestParam(name = "status", defaultValue = "") String status) {

		// Parameters khaali hon toh admin ko poori ticket list milegi.
		return repository.searchAdminTickets(keyword.strip(), status.strip());
	}
}