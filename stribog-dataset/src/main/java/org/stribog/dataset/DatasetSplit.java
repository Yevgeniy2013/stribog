package org.stribog.dataset;

public enum DatasetSplit {

    TRAIN("train.bin"),
    VALIDATION("validation.bin"),
    TEST("test.bin");

    private final String fileName;

    DatasetSplit(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }
}