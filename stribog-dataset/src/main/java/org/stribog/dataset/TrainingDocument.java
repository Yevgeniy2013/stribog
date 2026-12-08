package org.stribog.dataset;

public class TrainingDocument {

    private final String id;
    private final String text;

    public TrainingDocument(String id, String text) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Document ID cannot be empty");
        }

        if (text == null) {
            throw new IllegalArgumentException("Document text cannot be null");
        }

        this.id = id;
        this.text = text;
    }

    public String getId() {
        return id;
    }

    public String getText() {
        return text;
    }
}