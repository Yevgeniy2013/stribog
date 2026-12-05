package org.stribog.data.cleaner;

import java.text.Normalizer;

/** Immutable settings for {@link AdvancedTextCleaner}. Use {@link #builder()}. */
public final class AdvancedCleaningConfig {

    private final boolean repairEncoding;
    private final boolean parseHtml;
    private final boolean decodeEntities;
    private final Normalizer.Form unicodeForm; // null = no normalization
    private final boolean removeInvisibleChars;
    private final boolean removeUrls;
    private final boolean removeEmails;
    private final boolean normalizeWhitespace;
    private final boolean preserveParagraphs;
    private final boolean removeEmptyDocuments;
    private final int minimumCharacters;
    private final int maximumCharacters;
    private final double minimumLetterRatio;

    private AdvancedCleaningConfig(Builder b) {
        this.repairEncoding = b.repairEncoding;
        this.parseHtml = b.parseHtml;
        this.decodeEntities = b.decodeEntities;
        this.unicodeForm = b.unicodeForm;
        this.removeInvisibleChars = b.removeInvisibleChars;
        this.removeUrls = b.removeUrls;
        this.removeEmails = b.removeEmails;
        this.normalizeWhitespace = b.normalizeWhitespace;
        this.preserveParagraphs = b.preserveParagraphs;
        this.removeEmptyDocuments = b.removeEmptyDocuments;
        this.minimumCharacters = b.minimumCharacters;
        this.maximumCharacters = b.maximumCharacters;
        this.minimumLetterRatio = b.minimumLetterRatio;
    }

    public static Builder builder() { return new Builder(); }
    public static AdvancedCleaningConfig defaults() { return new Builder().build(); }

    public boolean repairEncoding() { return repairEncoding; }
    public boolean parseHtml() { return parseHtml; }
    public boolean decodeEntities() { return decodeEntities; }
    public Normalizer.Form unicodeForm() { return unicodeForm; }
    public boolean removeInvisibleChars() { return removeInvisibleChars; }
    public boolean removeUrls() { return removeUrls; }
    public boolean removeEmails() { return removeEmails; }
    public boolean normalizeWhitespace() { return normalizeWhitespace; }
    public boolean preserveParagraphs() { return preserveParagraphs; }
    public boolean removeEmptyDocuments() { return removeEmptyDocuments; }
    public int minimumCharacters() { return minimumCharacters; }
    public int maximumCharacters() { return maximumCharacters; }
    public double minimumLetterRatio() { return minimumLetterRatio; }

    public static final class Builder {
        private boolean repairEncoding = true;
        private boolean parseHtml = true;
        private boolean decodeEntities = true;
        private Normalizer.Form unicodeForm = Normalizer.Form.NFC;
        private boolean removeInvisibleChars = true;
        private boolean removeUrls = false;
        private boolean removeEmails = false;
        private boolean normalizeWhitespace = true;
        private boolean preserveParagraphs = true;
        private boolean removeEmptyDocuments = true;
        private int minimumCharacters = 1;
        private int maximumCharacters = Integer.MAX_VALUE;
        private double minimumLetterRatio = 0.0;

        public Builder repairEncoding(boolean v) { repairEncoding = v; return this; }
        public Builder parseHtml(boolean v) { parseHtml = v; return this; }
        public Builder decodeEntities(boolean v) { decodeEntities = v; return this; }
        /** NFC keeps text faithful; NFKC also folds ligatures/full-width forms. Null disables. */
        public Builder unicodeForm(Normalizer.Form v) { unicodeForm = v; return this; }
        public Builder removeInvisibleChars(boolean v) { removeInvisibleChars = v; return this; }
        public Builder removeUrls(boolean v) { removeUrls = v; return this; }
        public Builder removeEmails(boolean v) { removeEmails = v; return this; }
        public Builder normalizeWhitespace(boolean v) { normalizeWhitespace = v; return this; }
        /** true: keep single blank lines between paragraphs; false: flatten to one line. */
        public Builder preserveParagraphs(boolean v) { preserveParagraphs = v; return this; }
        public Builder removeEmptyDocuments(boolean v) { removeEmptyDocuments = v; return this; }
        public Builder minimumCharacters(int v) { minimumCharacters = v; return this; }
        public Builder maximumCharacters(int v) { maximumCharacters = v; return this; }
        /** Minimum share of letters among non-whitespace chars (0..1); filters symbol/number junk. */
        public Builder minimumLetterRatio(double v) { minimumLetterRatio = v; return this; }
        public AdvancedCleaningConfig build() { return new AdvancedCleaningConfig(this); }
    }
}
