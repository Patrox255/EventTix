package com.eventtix.orderBillingDetails;

import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface OrderBillingDetailsRepository extends JpaRepository<OrderBillingDetails, Long>, JpaSpecificationExecutor<OrderBillingDetails> {
    @EntityGraph(attributePaths = {"user"})
    @Query("""
        SELECT obd FROM OrderBillingDetails obd
        WHERE obd.id = :id
    """)
    Optional<OrderBillingDetails> findByIdWithUserData(Long id);
}