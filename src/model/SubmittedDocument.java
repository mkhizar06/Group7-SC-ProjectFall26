package model;

public final class SubmittedDocument {
    public final String name;
    public final String storedPath;

    public SubmittedDocument(String name, String storedPath) {
        this.name = name == null ? "" : name;
        this.storedPath = storedPath == null ? "" : storedPath;
    }

    @Override
    public String toString() {
        return name;
    }
}