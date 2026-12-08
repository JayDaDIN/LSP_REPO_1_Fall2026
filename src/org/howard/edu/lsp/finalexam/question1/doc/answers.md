# Question 1: Answers

## Part C: Design Explanation and Justification

### A. Pattern Identification

My refactored implementation uses the **Strategy** pattern. The pattern's three roles map to my classes as follows:

| Strategy role | Class in my implementation |
| --- | --- |
| Strategy interface | `PaymentStrategy`, which declares `String pay(double amount)` |
| Concrete strategies | `CreditCardPayment`, `PayPalPayment`, `BankTransferPayment` |
| Context | `PaymentProcessor` |

Each payment method's behavior lives in its own class that implements `PaymentStrategy`. For example,
`CreditCardPayment.pay()` returns `"Credit Card payment: $" + amount`. `PaymentProcessor` holds a reference to one
strategy at a time in its `currentStrategy` field. Its `processPayment(double amount)` method simply delegates with
`currentStrategy.pay(amount)`. It does not know or care which payment method it is using.

The client changes the behavior at runtime by calling `setPaymentType("PAYPAL")` on the *same* `PaymentProcessor`
instance. That call swaps the `currentStrategy` reference, which is the defining feature of Strategy: behavior is
selected by composition at runtime, not hard-coded with conditionals.

### B. Design Justification

I chose Strategy because the problem is a family of interchangeable algorithms: three ways to process a payment, with
more expected, selected at runtime. Strategy is designed for exactly that case. My design improves on the original in
these ways:

- **No conditional logic in `processPayment()`.** The original `if / else if` chain compared strings in
  `processPayment()`. My `processPayment()` is two statements: check that a strategy has been selected, then delegate.
  `setPaymentType()` also has no `if/else` chain. It looks up the name in a `Map<String, PaymentStrategy>` that the
  constructor fills.
- **Each behavior is encapsulated.** Each payment message lives in exactly one class. Changing the PayPal message
  means editing only `PayPalPayment`, and cannot break Credit Card or Bank Transfer processing. This follows the
  single responsibility principle.
- **Open/Closed Principle.** A new payment method is a new class that implements `PaymentStrategy`, added to the
  lookup map (or registered with `registerPaymentType()`). The existing strategy classes and `processPayment()` are
  not modified.
- **Runtime switching without a new processor.** Because `PaymentProcessor` *has a* `PaymentStrategy` (composition)
  rather than *being* one, one instance can switch between methods as often as needed, as
  `testSwitchBackToOriginalPaymentType` shows.
- **Behavior is preserved exactly.** The messages use the same string concatenation as the original
  (`"$" + amount`), so `100.0`, `50.5`, `0.0`, and `-10.0` print exactly as before, and no amount validation was
  added. An unsupported type still throws `IllegalArgumentException("Unsupported payment type")`; the throw now
  happens in `setPaymentType()`. Calling `processPayment()` before choosing a type throws `IllegalStateException`.
- **Easier to test.** Each strategy can be tested on its own, and the context can be tested apart from any
  particular payment method.

## Part D: Requirements Evolution

To add **Apple Pay** and **Google Pay**:

**Add two new classes** (in `org.howard.edu.lsp.finalexam.question1`, each in its own file):

1. `ApplePayPayment implements PaymentStrategy`. Its `pay(double amount)` returns `"Apple Pay payment: $" + amount`.
2. `GooglePayPayment implements PaymentStrategy`. Its `pay(double amount)` returns `"Google Pay payment: $" + amount`.

**Make them selectable by name.** There are two options:

- Modify only the `PaymentProcessor()` constructor by adding two lines that put the new strategies into the lookup
  map, for example `strategies.put("APPLEPAY", new ApplePayPayment());` and
  `strategies.put("GOOGLEPAY", new GooglePayPayment());`.
- Or, with no change to `PaymentProcessor` at all, call the existing public method
  `processor.registerPaymentType("APPLEPAY", new ApplePayPayment())` from the code that sets up the processor.

**What does not change:**

- The `PaymentStrategy` interface.
- The existing classes `CreditCardPayment`, `PayPalPayment`, and `BankTransferPayment`.
- `PaymentProcessor.processPayment(double)` and `PaymentProcessor.setPaymentType(String)`.

No conditional branches are added anywhere. Selection by name is still a map lookup, so case-insensitive matching
and the `"Unsupported payment type"` error apply to the new types automatically.

**Tests.** I would add tests such as `testApplePayPayment` and `testGooglePayPayment` to `PaymentProcessorTest`, and
extend the switching test to include the new types.
