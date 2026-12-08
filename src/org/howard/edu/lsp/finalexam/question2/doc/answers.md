# Question 2: Answers

## Part C: Design Explanation and Justification

### Design patterns used and how the implementation demonstrates them

**1. Factory Method (document creation)**

| Factory Method role | Class in my implementation |
| --- | --- |
| Product | `Document` interface, with `String generate()` |
| Concrete products | `PdfDocument`, `WordDocument`, `TextDocument` |
| Creator | abstract class `DocumentCreator`, with the factory method `protected abstract Document createDocument()` |
| Concrete creators | `PdfDocumentCreator`, `WordDocumentCreator`, `TextDocumentCreator` |

`DocumentCreator.generateDocument()` is the shared algorithm. It calls the factory method `createDocument()` to get a
document, calls `generate()` on it, and records the document in the registry. It works only with the `Document`
abstraction. Each subclass decides *which* concrete document to instantiate, for example
`PdfDocumentCreator.createDocument()` returns `new PdfDocument()`. This separates creating a document from using it.

**2. Singleton (shared registry)**

`DocumentRegistry` is a Singleton:

- Its constructor is `private`, so no other class can call `new DocumentRegistry()`.
- It holds its only instance in `private static final DocumentRegistry INSTANCE`.
- Code gets that instance only through `public static DocumentRegistry getInstance()`.

The class is `final` so it cannot be subclassed to get around the private constructor. Its `recordDocument()` and
`getDocumentCount()` methods are `synchronized` so the count stays correct if generators run on several threads.

### Justification of design choices

- **The original count bug was a design problem.** Each `DocumentGenerator` created its own `new DocumentRegistry()`,
  so generator 1 reported 2 and generator 2 reported 1. Making the registry a Singleton and having every generator
  call `DocumentRegistry.getInstance()` guarantees one registry. Both generators now report 3. I used eager
  initialization (`INSTANCE` is created when the class loads) because it is simple and thread-safe with no locking.
- **Factory Method removes the conditional logic.** The original `generate()` had an `if / else if` chain on the
  type string. Now each document type is a class, and polymorphism picks the behavior. `DocumentGenerator.generate()`
  finds the right creator in a `Map<String, DocumentCreator>` and calls `generateDocument()`, with no type-specific
  branches. The only remaining check is for an unsupported type, which throws
  `IllegalArgumentException("Unsupported document type")` as the original did.
- **Inheritance and polymorphism are used where they fit.** `DocumentCreator` is an abstract class rather than an
  interface because it shares real behavior (`generateDocument()`) with all subclasses while leaving one step
  (`createDocument()`) abstract. Making `generateDocument()` `final` ensures no subclass can skip the registry
  update. `Document` is an interface because the products share no implementation.
- **Counting is exactly once, and only on success.** `recordDocument()` is called in one place, after
  `document.generate()` returns. An unsupported type throws before any creator runs, so failed generations are never
  counted. `testApplicationWideDocumentCount` checks this.
- **Client code is unchanged.** Clients still call `generator.generate("PDF")` and `generator.getDocumentCount()`,
  and the messages are identical. Only the count differs, as intended.

### How the patterns work together

The two patterns meet in `DocumentCreator.generateDocument()`. The Factory Method half (`createDocument()`) varies by
subclass and produces the right `Document`. The Singleton half (`DocumentRegistry.getInstance().recordDocument()`) is
the same for every subclass and every `DocumentGenerator` instance. Because the registry update sits in the base
creator, every current and future document type is counted in the one shared registry automatically. A new creator
subclass cannot forget to update the count, and cannot create a second registry.

## Part D: Requirements Evolution

To add **HTML** and **CSV** documents:

**Add four new classes** (in `org.howard.edu.lsp.finalexam.question2`, each in its own file):

1. `HtmlDocument implements Document`. Its `generate()` returns `"Generating HTML document"`.
2. `CsvDocument implements Document`. Its `generate()` returns `"Generating CSV document"`.
3. `HtmlDocumentCreator extends DocumentCreator`. Its `createDocument()` returns `new HtmlDocument()`.
4. `CsvDocumentCreator extends DocumentCreator`. Its `createDocument()` returns `new CsvDocument()`.

**Make them selectable by name.** There are two options:

- Modify only the `DocumentGenerator()` constructor by adding `creators.put("HTML", new HtmlDocumentCreator());` and
  `creators.put("CSV", new CsvDocumentCreator());`.
- Or, with no change to `DocumentGenerator`, call the existing public method
  `generator.registerCreator("HTML", new HtmlDocumentCreator())` from the code that sets up the generator.

**What does not change:**

- The `Document` interface and the `DocumentCreator` base class.
- The existing products (`PdfDocument`, `WordDocument`, `TextDocument`) and creators (`PdfDocumentCreator`,
  `WordDocumentCreator`, `TextDocumentCreator`).
- `DocumentGenerator.generate()` and `DocumentGenerator.getDocumentCount()`.
- `DocumentRegistry`.

**Shared registry requirement.** No extra work is needed. `HtmlDocumentCreator` and `CsvDocumentCreator` inherit the
`final` method `generateDocument()`, which records every document in `DocumentRegistry.getInstance()`. HTML and CSV
documents are therefore counted in the same application-wide registry as PDF, Word, and Text. Because the registry's
constructor is private, the new classes could not create a separate registry even by mistake.

**Tests.** I would add `testHTMLGeneration` and `testCSVGeneration` to `DocumentGeneratorTest`, and extend the count
test to include HTML and CSV documents.
