package com.smartithelpdesk.boot;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tickets")
public class Ticket {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ticket_id")
	private Integer id;

	private String subject;
	private String description;
	private String category;
	private String priority;
	private String status;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "raised_by")
	private UserAccount raisedBy;

	protected Ticket() {
	}

	public Ticket(String subject, String description, String category, String priority, UserAccount raisedBy) {
		this.subject = subject;
		this.description = description;
		this.category = category;
		this.priority = priority;
		this.raisedBy = raisedBy;

		// Har naya ticket Open status se shuru hota hai.
		this.status = "Open";
	}

	public Integer getId() {
		return id;
	}

	public String getStatus() {
		return status;
	}
}