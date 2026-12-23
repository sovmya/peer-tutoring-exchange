package edu.sst.peertutoringexchange.validation;

public final class ValidationPatterns {

    private ValidationPatterns() {
    }

    // something@domain.tld, no spaces
    public static final String EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";
}