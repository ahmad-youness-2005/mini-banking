package com.ahmadyounes.minibanking.repository;

import com.ahmadyounes.minibanking.entity.Account;
import com.ahmadyounes.minibanking.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Page<Transaction> findByAccountOrderByTimestampDesc(Account account, Pageable pageable);
}
