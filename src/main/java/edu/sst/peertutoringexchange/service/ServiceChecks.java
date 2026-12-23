package edu.sst.peertutoringexchange.service;

import edu.sst.peertutoringexchange.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

// Defensive checks inside the service (the controller validates first; these catch anything that reaches the service)
final class ServiceChecks {

    static final int MAX_PAGE_SIZE = 100;
    static final int MAX_TAG_LENGTH = 40;

    private ServiceChecks() {
    }

    static void checkId(Long id, String name) {
        if (id == null || id <= 0) {
            throw new InvalidRequestException(name + " must be a positive integer",
                    Map.of(name, "must be a positive integer"));
        }
    }

    static void checkPaging(int page, int size) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (page < 0) {
            errors.put("page", "must be 0 or greater");
        }
        if (size < 1 || size > MAX_PAGE_SIZE) {
            errors.put("size", "must be between 1 and " + MAX_PAGE_SIZE);
        }
        if (!errors.isEmpty()) {
            throw new InvalidRequestException("Invalid paging parameters", errors);
        }
    }

    static void checkTag(String tag) {
        if (tag == null || tag.isBlank() || tag.trim().length() > MAX_TAG_LENGTH) {
            throw new InvalidRequestException("Invalid tag",
                    Map.of("tag", "must be 1 to " + MAX_TAG_LENGTH + " characters after trimming"));
        }
    }

    // PATCH: a field that was sent as explicit null is invalid (omit it to leave it unchanged)
    static void rejectExplicitNulls(Set<String> fields) {
        if (fields.isEmpty()) {
            return;
        }
        Map<String, String> errors = new LinkedHashMap<>();
        for (String field : fields) {
            errors.put(field, "must not be null; omit the field to leave it unchanged");
        }
        throw new InvalidRequestException("Explicit null is not allowed for: " + String.join(", ", fields), errors);
    }

    // Always sorted by generated ID ascending
    static Pageable pageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    }

    // Repositories take an int offset; a gigantic page number would overflow it, so answer without querying that page
    static boolean offsetOverflows(int page, int size) {
        return (long) page * size > Integer.MAX_VALUE;
    }

    static int totalPages(long totalElements, int size) {
        return (int) ((totalElements + size - 1) / size);
    }
}