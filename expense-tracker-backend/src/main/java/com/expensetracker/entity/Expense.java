package com.expensetracker.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * A single expense entry. Amount is stored as whole currency units
 * (e.g. 500 = $500), matching how the API accepts it.
 */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED) // required by JPA
public class Expense {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long amount;

    @Column(nullable = false)
    private String remark;

    @Column(nullable = false)
    private Instant createdAt;

    // Not Lombok-generated: createdAt is derived (Instant.now()), not just assigned.
    public Expense(Long amount, String remark) {
        this.amount = amount;
        this.remark = remark;
        this.createdAt = Instant.now();
    }

    // Deliberately not a blanket @Setter: id and createdAt are immutable
    // once the expense exists, so only amount/remark are ever mutable.
    public void updateDetails(Long amount, String remark) {
        this.amount = amount;
        this.remark = remark;
    }
}
