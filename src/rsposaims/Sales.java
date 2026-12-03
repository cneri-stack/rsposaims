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
public class Sales implements Serializable {
    private String transactionId;
    private String customerId;
    private String productId;
    private int quantity;
    private String date;
    private double totalAmount;

    public Sales(String transactionId, String customerId, String productId, String date, double totalAmount, int quantity) {
        this.transactionId = transactionId;
        this.customerId = customerId;
        this.productId = productId;
        this.quantity = quantity;
        this.date = date;
        this.totalAmount = totalAmount;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public String getTransactionId() {
        return transactionId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getProductId() {
        return productId;
    }

     public String getDate() {
        return date;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }
}
    

