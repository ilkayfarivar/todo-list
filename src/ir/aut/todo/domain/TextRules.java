package ir.aut.todo.domain;

final class TextRules {
    private TextRules() { }

    static String trimmedWithin(String raw, int max, String errorMessage) {
        String value = raw.trim();
        int length = value.codePointCount(0, value.length());
        if (length < 1 || length > max) throw new DomainException(errorMessage);
        return value;
    }
}
