package org.howard.edu.lsp.finalexam.question1;

/**
 * Strategy interface for processing a tuition payment. Each payment method
 * (Credit Card, PayPal, Bank Transfer, ...) supplies its own implementation,
 * so payment behavior can be swapped at runtime without changing the
 * {@link PaymentProcessor} that uses it.
 */
public interface PaymentStrategy {

    /**
     * Processes a payment of the given amount using this payment method.
     *
     * @param amount the payment amount; no validation is applied, so zero and
     *               negative amounts are processed as given
     * @return a message describing the processed payment
     */
    String pay(double amount);
}
