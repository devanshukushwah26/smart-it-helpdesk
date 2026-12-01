package com.smartithelpdesk.boot;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TicketSummaryController {

	private final TicketSummaryService service;

	public TicketSummaryController(TicketSummaryService service) {
		this.service = service;
	}

	@GetMapping("/health")
	public Map<String, String> health() {
		return Map.of("status", "UP");
	}

	@GetMapping("/health/db")
	public Map<String, String> databaseHealth() {
		return Map.of("database", service.getDatabaseName());
	}

	@GetMapping("/tickets/summary")
	public Map<String, Object> summary() {
		return service.getSummary();
	}
}

@Service
class TicketSummaryService {

	private final TicketRepository repository;

	TicketSummaryService(TicketRepository repository) {
		this.repository = repository;
	}

	String getDatabaseName() {
		return repository.getDatabaseName();
	}

	Map<String, Object> getSummary() {
		// Jis status ka koi ticket nahi hai, uska count 0 dikhana hai.
		Map<String, Long> counts = new LinkedHashMap<>();
		counts.put("Open", 0L);
		counts.put("In Progress", 0L);
		counts.put("Resolved", 0L);
		counts.put("Reopened", 0L);

		for (TicketRepository.StatusCount row : repository.countByStatus()) {
			counts.put(row.getStatus(), row.getTicketCount());
		}

		long total = counts.values().stream().mapToLong(Long::longValue).sum();
		return Map.of("total", total, "byStatus", counts);
	}
}