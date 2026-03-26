package com.example.malladmin.util;

import org.springframework.data.domain.Sort;

import java.util.Set;

public final class SortUtils {

    private SortUtils() {
    }

    public static Sort buildSort(String sortBy, String sortDirection, String defaultField, Set<String> allowedFields) {
        String field = allowedFields.contains(sortBy) ? sortBy : defaultField;
        Sort.Direction direction = "asc".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return Sort.by(direction, field);
    }
}
