package com.eventtix.generic;

import jakarta.persistence.criteria.*;

public final class SpecificationHelper {
    private SpecificationHelper() {}
    public static <R, J> Join<R, J> getOrCreate(
            Root<R> root,
            String attribute
    ) {
        return root.getJoins().stream()
                .filter(join -> join.getAttribute().getName().equals(attribute))
                .map(join -> (Join<R, J>) join)
                .findFirst()
                .orElseGet(() -> root.join(attribute));
    }
}

