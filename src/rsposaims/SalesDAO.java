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
public interface SalesDAO {
    public boolean addSale(Sales newSales);
    public List<Sales> getAllSales();
    public List<Sales> searchSales(String keyword);
}
