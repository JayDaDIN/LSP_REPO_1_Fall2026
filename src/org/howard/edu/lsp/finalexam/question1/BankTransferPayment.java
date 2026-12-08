package org.howard.edu.lsp.finalexam.question1;

/**
 * Concrete strategy that processes a payment by Bank Transfer.
 */
public class BankTransferPayment implements PaymentStrategy {

    /**
     * Processes a Bank Transfer payment.
     *
     * @param amount the payment amount
     * @return the message {@code "Bank Transfer payment: $<amount>"}
     */
    @Override
    public String pay(double amount) {
        return "Bank Transfer payment: $" + amount;
    }
}
