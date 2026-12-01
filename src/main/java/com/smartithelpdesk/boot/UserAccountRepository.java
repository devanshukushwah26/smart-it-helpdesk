package com.smartithelpdesk.boot;

import java.util.Optional;

import org.springframework.data.repository.Repository;

public interface UserAccountRepository extends Repository<UserAccount, Integer> {

	// Spring Data email field se matching account ki query banata hai.
	Optional<UserAccount> findByEmail(String email);
}