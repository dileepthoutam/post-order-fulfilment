package com.dileep;

public class ReceiptDocument {

    private final String fileName;
    private final String contents;

    public ReceiptDocument(String fileName, String contents) {
        this.fileName = fileName;
        this.contents = contents;
    }

    public String getFileName() {
        return fileName;
    }

    public String getContents() {
        return contents;
    }
}
