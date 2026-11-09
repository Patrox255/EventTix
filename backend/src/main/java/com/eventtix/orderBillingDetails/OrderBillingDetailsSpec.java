package com.eventtix.orderBillingDetails;

import com.eventtix.orderBillingDetails.entities.OrderBillingDetails;
import org.springframework.data.jpa.domain.Specification;

public class OrderBillingDetailsSpec {
    public static Specification<OrderBillingDetails> hasUserId(Integer userId) {
        return (root, query, criteriaBuilder) -> {
            if (userId == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("user").get("id"), userId);
        };
    }
}
