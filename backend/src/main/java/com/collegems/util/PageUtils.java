package com.collegems.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageUtils {

    private static final int MAX_PAGE_SIZE = 100;
    private static final int DEFAULT_PAGE_SIZE = 10;

    private PageUtils() {
    }

    public static Pageable buildPageable(int page, int size, String sortBy, String sortDir) {
        int safePage = Math.max(page, 0);
        int safeSize = (size <= 0 || size > MAX_PAGE_SIZE) ? DEFAULT_PAGE_SIZE : size;
        Sort.Direction direction = "desc".equalsIgnoreCase(sortDir) ? Sort.Direction.DESC : Sort.Direction.ASC;
        String safeSortBy = (sortBy == null || sortBy.isBlank()) ? "id" : sortBy;
        return PageRequest.of(safePage, safeSize, Sort.by(direction, safeSortBy));
    }

    /**
     * Builds a lower-cased, wildcard-wrapped LIKE pattern (e.g. "%greenfield%") for use
     * with repository search queries.
     *
     * Intentionally built in Java rather than via JPQL's CONCAT(LOWER(:search)) — wrapping
     * a bind parameter in CONCAT() inside the query leaves PostgreSQL's JDBC driver unable
     * to infer the parameter's type at prepare-time in some PostgreSQL/PgJDBC version
     * combinations, causing it to bind the parameter as bytea instead of text and fail
     * with "function lower(bytea) does not exist". Pre-building the full pattern string
     * here means the parameter is always sent as a plain String, sidestepping the issue.
     */
    public static String buildLikePattern(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        return "%" + search.trim().toLowerCase() + "%";
    }
}
