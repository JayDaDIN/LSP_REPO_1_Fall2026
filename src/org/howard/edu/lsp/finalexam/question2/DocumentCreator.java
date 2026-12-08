package org.howard.edu.lsp.finalexam.question2;

/**
 * Creator in the Factory Method pattern. Subclasses decide which concrete
 * {@link Document} to create by implementing {@link #createDocument()}. This
 * class holds the generation steps that every document type shares: create the
 * document, generate it, and record it in the shared {@link DocumentRegistry}.
 */
public abstract class DocumentCreator {

    /**
     * Factory method: creates the document object this creator is responsible for.
     *
     * @return a new document
     */
    protected abstract Document createDocument();

    /**
     * Creates and generates a document, then records it in the application-wide
     * registry. The count is incremented only after generation succeeds, so a
     * failed generation is never counted.
     *
     * @return the generation message of the created document
     */
    public final String generateDocument() {
        Document document = createDocument();
        String result = document.generate();
        DocumentRegistry.getInstance().recordDocument();
        return result;
    }
}
