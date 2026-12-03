/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package rsposaims;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.ArrayList;
/**
 *
 * @author fernandoenad
 */
public class CategoryDAOImpl implements CategoryDAO{
    private final List<Category> categories = new ArrayList<>();
    private static final Path DATA_FILE = Paths.get("dbcat.dat");
    
    public CategoryDAOImpl(){
        loadFromFile();
    }
    
    public boolean loadFromFile(){
        if(Files.exists(DATA_FILE)){
            try{
                ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA_FILE));
                Object stored = in.readObject();
                
                if(!(stored instanceof ArrayList<?>)){
                    return false;
                }
                
                ArrayList<?> loaded = (ArrayList<?>) stored;
                
                for(int i=0; i<loaded.size(); i++){
                    if(!(loaded.get(i) instanceof Category)){
                        return false;
                    }
                }
                
                this.categories.clear();
                
                for (int i=0; i<loaded.size(); i++){
                    this.categories.add((Category) loaded.get(i));
                }
                
                return true;
            } catch (Exception e){
                return false;
            }
        }
        
        return true;
    }
    
    public boolean saveToFile(){
        Path temp = DATA_FILE.resolveSibling("dbcat.dat.tmp");
        
        try{
            ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp));
            out.writeObject(this.categories);
            
            Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e){
            return false;
        }
    }
    
    public boolean addCategory(Category newCategory){
        int index = getIndex(newCategory.getCategoryId());
        
        if(index == -1){
            this.categories.add(newCategory);
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public List<Category> getAllCategories(){
        return this.categories;
    }
    
    public List<Category> searchCategories(String keyword){
        List<Category> results = new ArrayList<>();
        String search = keyword.toLowerCase();
        
        for(int i=0; i<this.categories.size(); i++){
            if(this.categories.get(i).getCategoryId().toLowerCase().contains(search) || 
                    this.categories.get(i).getCategoryName().toLowerCase().contains(search)) { 
                    results.add(this.categories.get(i));
            }
        }
        
        return results;
    }
    
    public boolean updateCategory(String categoryId, Category updatedCategory){
        int index = getIndex(categoryId);
        
        if(index > -1){
            this.categories.get(index).setCategoryId(updatedCategory.getCategoryId());
            this.categories.get(index).setCategoryName(updatedCategory.getCategoryName());
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public boolean deleteCategory(String categoryId){
        int index = getIndex(categoryId);
        
        if(index > -1){
            this.categories.remove(index);
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public int getIndex(String categoryId){
        for(int i=0; i<this.categories.size(); i++){
            if(this.categories.get(i).getCategoryId().equals(categoryId)){
                return i;
            }
        }
        
        return -1;
    }
}