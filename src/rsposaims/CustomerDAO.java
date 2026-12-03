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
public interface CustomerDAO {
    public boolean addCustomer(Customer newCustomer);
    public List<Customer> getAllCustomers();
    public List<Customer> searchCustomers(String keyword);
    public boolean updateCustomer(String customerId, Customer updatedCustomer);
    public boolean deleteCustomer(String customerId);
    
}
