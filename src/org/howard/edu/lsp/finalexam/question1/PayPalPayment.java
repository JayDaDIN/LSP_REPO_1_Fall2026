package org.howard.edu.lsp.finalexam.question1;

/**
 * Concrete strategy that processes a payment through PayPal.
 */
public class PayPalPayment implements PaymentStrategy {

    /**
     * Processes a PayPal payment.
     *
     * @param amount the payment amount
     * @return the message {@code "PayPal payment: $<amount>"}
     */
    @Override
    public String pay(double amount) {
        return "PayPal payment: $" + amount;
    }
}
