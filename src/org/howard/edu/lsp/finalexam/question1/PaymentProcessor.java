package org.howard.edu.lsp.finalexam.question1;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Context class in the Strategy pattern. A {@code PaymentProcessor} holds the
 * currently selected {@link PaymentStrategy} and delegates every payment to it.
 * The selected strategy can be changed at runtime with
 * {@link #setPaymentType(String)}, so one processor instance can handle any
 * supported payment method.
 *
 * <p>Payment type names are mapped to strategies through a lookup table instead
 * of conditional logic. A new payment method is added by writing a new
 * {@code PaymentStrategy} class and registering it under its name; neither the
 * existing strategies nor {@link #processPayment(double)} change.</p>
 */
public class PaymentProcessor {

    /** Available strategies, keyed by upper-case payment type name. */
    private final Map<String, PaymentStrategy> strategies = new HashMap<>();

    /** The currently selected strategy, or {@code null} if none has been selected yet. */
    private PaymentStrategy currentStrategy;

    /**
     * Creates a processor that supports the "CREDIT", "PAYPAL", and "BANK"
     * payment types. No payment type is selected initially.
     */
    public PaymentProcessor() {
        strategies.put("CREDIT", new CreditCardPayment());
        strategies.put("PAYPAL", new PayPalPayment());
        strategies.put("BANK", new BankTransferPayment());
    }

    /**
     * Makes an additional payment method available under the given name. This is
     * the extension point for new payment methods.
     *
     * @param paymentType the name used to select the strategy; matched case-insensitively
     * @param strategy the strategy that processes payments of this type
     * @throws IllegalArgumentException if either argument is {@code null}
     */
    public void registerPaymentType(String paymentType, PaymentStrategy strategy) {
        if (paymentType == null || strategy == null) {
            throw new IllegalArgumentException("Payment type and strategy must not be null");
        }
        strategies.put(normalize(paymentType), strategy);
    }

    /**
     * Selects the payment method used by subsequent calls to
     * {@link #processPayment(double)}. The name is case-insensitive.
     *
     * @param paymentType "CREDIT", "PAYPAL", "BANK", or another registered type
     * @throws IllegalArgumentException with the message "Unsupported payment type"
     *         if the type is {@code null} or not registered; the previous selection is kept
     */
    public void setPaymentType(String paymentType) {
        PaymentStrategy strategy = (paymentType == null) ? null : strategies.get(normalize(paymentType));
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported payment type");
        }
        currentStrategy = strategy;
    }

    /**
     * Processes a payment using the currently selected payment method.
     *
     * @param amount the payment amount; zero and negative amounts are processed as given
     * @return the message produced by the selected payment method
     * @throws IllegalStateException if no payment type has been selected
     */
    public String processPayment(double amount) {
        if (currentStrategy == null) {
            throw new IllegalStateException("No payment type selected");
        }
        return currentStrategy.pay(amount);
    }

    /**
     * Converts a payment type name to the upper-case key used in the lookup table.
     *
     * @param paymentType the payment type name
     * @return the name in upper case
     */
    private static String normalize(String paymentType) {
        return paymentType.toUpperCase(Locale.ROOT);
    }
}
