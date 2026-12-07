package com.cosmocats.marketplace.infrastructure.persistence;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class ConstraintViolationsTest {

    private static DataIntegrityViolationException violationOf(String constraintName) {
        return new DataIntegrityViolationException("violation",
                new ConstraintViolationException("violation", new SQLException("violation"), constraintName));
    }

    @Test
    void matchesConstraintNameIgnoringCase() {
        assertThat(ConstraintViolations.isViolationOf(violationOf("UQ_CATEGORY_NAME"), "uq_category_name")).isTrue();
    }

    @Test
    void doesNotMatchOtherConstraint() {
        assertThat(ConstraintViolations.isViolationOf(violationOf("ck_product_price"), "uq_category_name")).isFalse();
    }

    @Test
    void doesNotMatchViolationWithoutConstraintCause() {
        assertThat(ConstraintViolations.isViolationOf(new DataIntegrityViolationException("violation"),
                "uq_category_name")).isFalse();
    }
}
