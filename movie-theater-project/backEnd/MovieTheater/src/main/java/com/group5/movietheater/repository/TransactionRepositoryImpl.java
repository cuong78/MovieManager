package com.group5.movietheater.repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.*;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import com.group5.movietheater.entity.Booking;
import com.group5.movietheater.entity.Transaction;
import com.group5.movietheater.entity.User;

@Repository
public class TransactionRepositoryImpl implements TransactionRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Transaction> searchTransactionsCustom(
            String email,
            String bookingId,
            String status,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable) {

        CriteriaBuilder cb = entityManager.getCriteriaBuilder();

        // Main query
        CriteriaQuery<Transaction> query = cb.createQuery(Transaction.class);
        Root<Transaction> transaction = query.from(Transaction.class);
        Join<Transaction, Booking> booking = transaction.join("booking", JoinType.INNER);
        Join<Booking, User> user = booking.join("user", JoinType.INNER);

        List<Predicate> predicates = new ArrayList<>();

        // Email filter
        if (email != null && !email.trim().isEmpty()) {
            predicates.add(cb.like(cb.lower(user.get("email")), "%" + email.toLowerCase() + "%"));
        }

        // Booking ID filter
        if (bookingId != null && !bookingId.trim().isEmpty()) {
            predicates.add(cb.like(booking.get("bookingId"), "%" + bookingId + "%"));
        }

        // Status filter
        if (status != null && !status.trim().isEmpty()) {
            predicates.add(cb.equal(cb.lower(transaction.get("status")), status.toLowerCase()));
        }

        // Date range filters
        if (fromDate != null) {
            predicates.add(cb.greaterThanOrEqualTo(transaction.get("transactionDate"), fromDate));
        }

        if (toDate != null) {
            predicates.add(cb.lessThanOrEqualTo(transaction.get("transactionDate"), toDate));
        }

        query.where(predicates.toArray(new Predicate[0]));
        query.orderBy(cb.desc(transaction.get("transactionDate")));

        TypedQuery<Transaction> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult((int) pageable.getOffset());
        typedQuery.setMaxResults(pageable.getPageSize());

        List<Transaction> transactions = typedQuery.getResultList();

        // Count query
        CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
        Root<Transaction> countRoot = countQuery.from(Transaction.class);
        Join<Transaction, Booking> countBooking = countRoot.join("booking", JoinType.INNER);
        Join<Booking, User> countUser = countBooking.join("user", JoinType.INNER);

        List<Predicate> countPredicates = new ArrayList<>();

        // Apply same filters for count
        if (email != null && !email.trim().isEmpty()) {
            countPredicates.add(cb.like(cb.lower(countUser.get("email")), "%" + email.toLowerCase() + "%"));
        }

        if (bookingId != null && !bookingId.trim().isEmpty()) {
            countPredicates.add(cb.like(countBooking.get("bookingId"), "%" + bookingId + "%"));
        }

        if (status != null && !status.trim().isEmpty()) {
            countPredicates.add(cb.equal(cb.lower(countRoot.get("status")), status.toLowerCase()));
        }

        if (fromDate != null) {
            countPredicates.add(cb.greaterThanOrEqualTo(countRoot.get("transactionDate"), fromDate));
        }

        if (toDate != null) {
            countPredicates.add(cb.lessThanOrEqualTo(countRoot.get("transactionDate"), toDate));
        }

        countQuery.select(cb.count(countRoot));
        countQuery.where(countPredicates.toArray(new Predicate[0]));

        Long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(transactions, pageable, total);
    }
}
