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
public class ProductDAOImpl implements ProductDAO{
    private final List<Product> products = new ArrayList<>();
    private static final Path DATA_FILE = Paths.get("dbprod.dat");
    
    public ProductDAOImpl(){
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
                    if(!(loaded.get(i) instanceof Product)){
                        return false;
                    }
                }
                
                this.products.clear();
                
                for (int i=0; i<loaded.size(); i++){
                    this.products.add((Product) loaded.get(i));
                }
                
                return true;
            } catch (Exception e){
                return false;
            }
        }
        
        return true;
    }
    
    public boolean saveToFile(){
        Path temp = DATA_FILE.resolveSibling("dbprod.dat.tmp");
        
        try{
            ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp));
            out.writeObject(this.products);
            
            Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e){
            return false;
        }
    }
    
    public boolean addProduct(Product newProduct){
        int index = getIndex(newProduct.getProductId());
        
        if(index == -1){
            this.products.add(newProduct);
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public List<Product> getAllProducts(){
        return this.products;
    }
    
    public List<Product> searchProducts(String keyword){
        List<Product> results = new ArrayList<>();
        String search = keyword.toLowerCase();
        
        for(int i=0; i<this.products.size(); i++){
            if(this.products.get(i).getProductId().toLowerCase().contains(search) || 
                    this.products.get(i).getProductName().toLowerCase().contains(search) ||
                    this.products.get(i).getCategoryId().toLowerCase().contains(search) ||
                    String.valueOf(this.products.get(i).getPrice()).contains(search) ||
                    String.valueOf(this.products.get(i).getQuantity()).contains(search)) { 
                    results.add(this.products.get(i));
            }
        }
        
        return results;
    }
    
    public boolean updateProduct(String productId, Product updatedProduct){
        int index = getIndex(productId);
        if (index == -1) {
            return false;
        }
        int updatedIndex = getIndex(updatedProduct.getProductId());
        if (updatedIndex != -1 && updatedIndex != index) {
            return false;
        }
        
        if(index > -1){
            this.products.get(index).setProductId(updatedProduct.getProductId());
            this.products.get(index).setProductName(updatedProduct.getProductName());
            this.products.get(index).setCategoryId(updatedProduct.getCategoryId());
            this.products.get(index).setPrice(updatedProduct.getPrice());
            this.products.get(index).setQuantity(updatedProduct.getQuantity());
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public boolean deleteProduct(String productId){
        int index = getIndex(productId);
        
        if(index > -1){
            this.products.remove(index);
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public int getIndex(String productId){
        for(int i=0; i<this.products.size(); i++){
            if(this.products.get(i).getProductId().equals(productId)){
                return i;
            }
        }
        
        return -1;
    }
}
