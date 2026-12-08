package org.howard.edu.lsp.finalexam.question2;

/**
 * Product interface in the Factory Method pattern: a document that can be
 * generated. Generation is represented by a message string; no file is written.
 */
public interface Document {

    /**
     * Generates this document.
     *
     * @return a message describing the generated document
     */
    String generate();
}
