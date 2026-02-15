package com.learning.spring.springLearning.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.learning.spring.springLearning.entity.Accounts;
import com.learning.spring.springLearning.entity.Customer;

@Repository
public interface AccountsRepo extends JpaRepository<Accounts, Long>{
	Optional<Accounts> findByCustomerId(Long customerId);
    void deleteByCustomerId(Long customerId);

}
