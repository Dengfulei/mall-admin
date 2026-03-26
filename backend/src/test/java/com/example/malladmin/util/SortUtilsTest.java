package com.example.malladmin.util;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortUtilsTest {

    @Test
    void shouldFallbackToDefaultFieldWhenSortFieldNotAllowed() {
        Sort sort = SortUtils.buildSort("hackField", "asc", "createdAt", Set.of("createdAt", "name"));
        Sort.Order order = sort.iterator().next();
        assertEquals("createdAt", order.getProperty());
        assertEquals(Sort.Direction.ASC, order.getDirection());
    }
}
