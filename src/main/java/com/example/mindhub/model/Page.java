package com.example.mindhub.model;

import java.util.List;

// One page of a longer list, used by the module list and the result list
public record Page<T>(List<T> items, int number, int totalPages) {

    public static <T> Page<T> of(List<T> all, int number, int size) {
        int totalPages = Math.max(1, (all.size() + size - 1) / size);
        int current = Math.min(Math.max(number, 1), totalPages);
        int start = (current - 1) * size;
        int end = Math.min(start + size, all.size());

        return new Page<>(all.subList(start, end), current, totalPages);
    }
}
