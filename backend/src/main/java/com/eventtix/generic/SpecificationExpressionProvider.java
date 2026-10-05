package com.eventtix.generic;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Root;

@FunctionalInterface
public interface SpecificationExpressionProvider<T> {
    Expression<?> getExpression(Root<T> root, CriteriaQuery<?> query, CriteriaBuilder cb);
}
