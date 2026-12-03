/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rsposaims;

import java.io.Serializable;

/**
 *
 * @author User
 */
public class Payment implements Serializable {
    private String paymentId;
    private String transactionId;
    private String customerId;
    private double balance;
    private double paid;
    private double remaining;

    public Payment(String paymentId, String transactionId, String customerId, double balance, double paid, double remaining) {
        this.paymentId = paymentId;
        this.transactionId = transactionId;
        this.customerId = customerId;
        this.balance = balance;
        this.paid = paid;
        this.remaining = remaining;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public double getBalance() {
        return balance;
    }

    public double getPaid() {
        return paid;
    }

    public double getRemaining() {
        return remaining;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    public void setPaid(double paid) {
        this.paid = paid;
    }

    public void setRemaining(double remaining) {
        this.remaining = remaining;
    }
    
    
}
