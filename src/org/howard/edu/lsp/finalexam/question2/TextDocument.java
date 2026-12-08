package org.howard.edu.lsp.finalexam.question2;

/**
 * Concrete product: a plain Text document.
 */
public class TextDocument implements Document {

    /**
     * Generates a Text document.
     *
     * @return the message "Generating Text document"
     */
    @Override
    public String generate() {
        return "Generating Text document";
    }
}
