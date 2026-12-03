/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package rsposaims;

import java.util.List;

/**
 *
 * @author User
 */
public interface PaymentDAO {
    public boolean addPayment(Payment newPayment);
    public List<Payment> getAllPayments();
    public List<Payment> searchPayments(String keyword);
}
