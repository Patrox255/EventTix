package com.eventtix.order;

import com.eventtix.order.entities.Order;
import com.eventtix.order.entities.OrderStatusEnum;
import lombok.AllArgsConstructor;
import org.springframework.data.jpa.domain.Specification;

@AllArgsConstructor
public class OrderSpec {
    public static Specification<Order> hasOrderStatus(OrderStatusEnum orderStatus) {
        return (root, query, criteriaBuilder) -> {
            if (orderStatus == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(root.get("status").get("status"), "%" + orderStatus + "%");
        };
    }

    public static Specification<Order> hasMinTotalPrice(Double minTotalPrice) {
        return (root, query, criteriaBuilder) -> {
            if (minTotalPrice == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.greaterThanOrEqualTo(root.get("totalPrice"), minTotalPrice);
        };
    }

    public static Specification<Order> hasMaxTotalPrice(Double maxTotalPrice) {
        return (root, query, criteriaBuilder) -> {
            if (maxTotalPrice == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.lessThanOrEqualTo(root.get("totalPrice"), maxTotalPrice);
        };
    }

    public static Specification<Order> hasUserOrderNumber(String userOrderNumber) {
        return (root, query, criteriaBuilder) -> {
            if (userOrderNumber == null || userOrderNumber.isEmpty()) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.like(root.get("userOrderNumber"), "%" + userOrderNumber + "%");
        };
    }

    public static Specification<Order> hasMinTicketsCount(Long minTicketsCount) {
        return (root, query, criteriaBuilder) -> {
            if (minTicketsCount == null) {
                return criteriaBuilder.conjunction();
            }
            // Can use the ticketsCount @Formula in the Order entity to filter by minTicketsCount
            return criteriaBuilder.greaterThanOrEqualTo(root.get("ticketsCount"), minTicketsCount);
        };
    }

    public static Specification<Order> hasMaxTicketsCount(Long maxTicketsCount) {
        return (root, query, criteriaBuilder) -> {
            if (maxTicketsCount == null) {
                return criteriaBuilder.conjunction();
            }
            // Can use the ticketsCount @Formula in the Order entity to filter by maxTicketsCount
            return criteriaBuilder.lessThanOrEqualTo(root.get("ticketsCount"), maxTicketsCount);
        };
    }

    public static Specification<Order> hasUserId(Integer id) {
        return (root, query, criteriaBuilder) -> {
            if (id == null) {
                return criteriaBuilder.conjunction();
            }
            return criteriaBuilder.equal(root.get("user").get("id"), id);
        };
    }
}
