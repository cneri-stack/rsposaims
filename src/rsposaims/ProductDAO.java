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
public interface ProductDAO {
    public boolean addProduct(Product newProduct);
    public List<Product> getAllProducts();
    public List<Product> searchProducts(String keyword);
    public boolean updateProduct(String productId, Product updatedProduct);
    public boolean deleteProduct(String productId);

    
}
