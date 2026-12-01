package com.smartithelpdesk.boot;

import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface TicketRepository extends Repository<Ticket, Integer> {

	Ticket save(Ticket ticket);

	@Query(value = "SELECT DATABASE()", nativeQuery = true)
	String getDatabaseName();

	@Query("""
			select t.status as status, count(t) as ticketCount
			from Ticket t
			group by t.status
			""")
	List<StatusCount> countByStatus();

	List<TicketRow> findByRaisedBy_EmailOrderByIdDesc(String email);

	// Khaali keyword ya status us filter ko off rakhta hai.
	@Query(value = """
			SELECT t.ticket_id AS id, t.subject AS subject, t.category AS category,
			       t.priority AS priority, t.status AS status,
			       reporter.full_name AS raisedBy,
			       COALESCE(assignee.full_name, 'Unassigned') AS assignedTo,
			       assignee.email AS assigneeEmail
			FROM tickets t
			JOIN users reporter ON reporter.user_id = t.raised_by
			LEFT JOIN users assignee ON assignee.user_id = t.assigned_to
			WHERE (:keyword = '' OR LOCATE(:keyword, t.subject) > 0)
			  AND (:status = '' OR t.status = :status)
			ORDER BY t.created_at DESC, t.ticket_id DESC
			""", nativeQuery = true)
	List<AdminTicketRow> searchAdminTickets(@Param("keyword") String keyword, @Param("status") String status);

	@Transactional
	@Modifying
	@Query("""
			update Ticket t set t.status = 'In Progress'
			where t.id = :id and t.status in ('Open', 'Reopened')
			""")
	int startWork(@Param("id") int id);

	@Transactional
	@Modifying
	@Query("""
			update Ticket t set t.status = 'Resolved'
			where t.id = :id and t.status = 'In Progress'
			""")
	int resolve(@Param("id") int id);

	@Transactional
	@Modifying
	@Query("""
			update Ticket t set t.status = 'Reopened'
			where t.id = :id and t.status = 'Resolved'
			  and t.raisedBy.id in (
			      select u.id from UserAccount u where u.email = :email
			  )
			""")
	int reopenOwnedTicket(@Param("id") int id, @Param("email") String email);

	@Transactional
	@Modifying
	@Query("update Ticket t set t.priority = :priority where t.id = :id")
	int updatePriority(@Param("id") int id, @Param("priority") String priority);

	// Sirf eligible ADMIN account ka user_id ticket mein save karo.
	@Transactional
	@Modifying
	@Query(value = """
			UPDATE tickets t
			JOIN users u ON u.email = :email AND u.role = 'ADMIN'
			SET t.assigned_to = u.user_id
			WHERE t.ticket_id = :id
			""", nativeQuery = true)
	int assignTicket(@Param("id") int id, @Param("email") String email);

	interface StatusCount {
		String getStatus();

		Long getTicketCount();
	}

	interface TicketRow {
		Integer getId();

		String getSubject();

		String getCategory();

		String getPriority();

		String getStatus();
	}

	interface AdminTicketRow extends TicketRow {
		String getRaisedBy();

		String getAssignedTo();

		String getAssigneeEmail();
	}
}