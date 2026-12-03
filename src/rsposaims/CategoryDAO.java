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
public interface CategoryDAO {
    public boolean addCategory(Category newCategory);
    public List<Category> getAllCategories();
    public List<Category> searchCategories(String keyword);
    public boolean updateCategory(String categoryId, Category updatedCategory);
    public boolean deleteCategory(String categoryId);
}
