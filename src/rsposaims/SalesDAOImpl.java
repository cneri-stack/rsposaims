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
public class SalesDAOImpl implements SalesDAO {
    private final List<Sales> sales = new ArrayList<>();
    private static final Path DATA_FILE = Paths.get("dbsale.dat");
    
    public SalesDAOImpl(){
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
                    if(!(loaded.get(i) instanceof Sales)){
                        return false;
                    }
                }
                
                this.sales.clear();
                
                for (int i=0; i<loaded.size(); i++){
                    this.sales.add((Sales) loaded.get(i));
                }
                
                return true;
            } catch (Exception e){
                return false;
            }
        }
        
        return true;
    }
    
    public boolean saveToFile(){
         Path temp = DATA_FILE.resolveSibling("dbsale.dat.tmp");
        
        try{
            ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp));
            out.writeObject(this.sales);
            
            Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e){
            return false;
        }
    }
    
    public boolean addSale(Sales newSales){
        int index = getIndex(newSales.getTransactionId());
        
        if(index == -1){
            this.sales.add(newSales);
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public List<Sales> getAllSales(){
        return this.sales;
    }
    
    public List<Sales> searchSales(String keyword){
        List<Sales> results = new ArrayList<>();
        String search = keyword.toLowerCase();
        
        for(int i=0; i<this.sales.size(); i++){
            if(this.sales.get(i).getTransactionId().toLowerCase().contains(search) || 
                    this.sales.get(i).getCustomerId().toLowerCase().contains(search) ||
                    this.sales.get(i).getProductId().toLowerCase().contains(search) ||
                    String.valueOf(this.sales.get(i).getQuantity()).contains(search) ||
                    this.sales.get(i).getDate().toLowerCase().contains(search) ||
                    String.valueOf(this.sales.get(i).getTotalAmount()).contains(search)) { 
                    results.add(this.sales.get(i));
            }
        }
        
        return results;
    }
    
    public int getIndex(String transactionId){
        for(int i=0; i<this.sales.size(); i++){
            if(this.sales.get(i).getTransactionId().equals(transactionId)){
                return i;
            }
        }
        
        return -1;
        }
}

