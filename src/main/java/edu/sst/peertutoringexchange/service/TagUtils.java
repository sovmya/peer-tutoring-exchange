package edu.sst.peertutoringexchange.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

final class TagUtils {

    private TagUtils() {
    }

    // Trim, drop blanks, drop case-insensitive duplicates (keeps first spelling and order)
    static List<String> clean(List<String> tags) {
        List<String> result = new ArrayList<>();
        if (tags == null) {
            return result;
        }
        Set<String> seen = new HashSet<>();
        for (String raw : tags) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String tag = raw.trim();
            if (seen.add(tag.toLowerCase())) {
                result.add(tag);
            }
        }
        return result;
    }
}