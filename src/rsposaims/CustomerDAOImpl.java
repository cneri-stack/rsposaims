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
public class CustomerDAOImpl implements CustomerDAO{
    private final List<Customer> customers = new ArrayList<>();
    private static final Path DATA_FILE = Paths.get("dbcus.dat");
    
    public CustomerDAOImpl(){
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
                    if(!(loaded.get(i) instanceof Customer)){
                        return false;
                    }
                }
                
                this.customers.clear();
                
                for (int i=0; i<loaded.size(); i++){
                    this.customers.add((Customer) loaded.get(i));
                }
                
                return true;
            } catch (Exception e){
                return false;
            }
        }
        
        return true;
    }
    
    public boolean saveToFile(){
        Path temp = DATA_FILE.resolveSibling("dbcus.dat.tmp");
        
        try{
            ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp));
            out.writeObject(this.customers);
            
            Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e){
            return false;
        }
    }
    
    public boolean addCustomer(Customer newCustomer){
        int index = getIndex(newCustomer.getCustomerId());
        
        if(index == -1){
            this.customers.add(newCustomer);
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public List<Customer> getAllCustomers(){
        return this.customers;
    }
    
    public List<Customer> searchCustomers(String keyword){
        List<Customer> results = new ArrayList<>();
        String search = keyword.toLowerCase();
        
        for(int i=0; i<this.customers.size(); i++){
            if(this.customers.get(i).getPhoneNumber().toLowerCase().contains(search) || 
                    this.customers.get(i).getFirstName().toLowerCase().contains(search) || 
                    this.customers.get(i).getLastName().toLowerCase().contains(search) ||
                    this.customers.get(i).getCustomerId().toLowerCase().contains(search) ||
                    this.customers.get(i).getAddress().toLowerCase().contains(search)){
                results.add(this.customers.get(i));
            }
        }
        
        return results;
    }
    
    public boolean updateCustomer(String customerId, Customer updatedCustomer){
        int index = getIndex(customerId);
        
        if(index > -1){
            this.customers.get(index).setCustomerId(updatedCustomer.getCustomerId());
            this.customers.get(index).setFirstName(updatedCustomer.getFirstName());
            this.customers.get(index).setLastName(updatedCustomer.getLastName());
            this.customers.get(index).setPhoneNumber(updatedCustomer.getPhoneNumber());
            this.customers.get(index).setAddress(updatedCustomer.getAddress());
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public boolean deleteCustomer(String customerId){
        int index = getIndex(customerId);
        
        if(index > -1){
            this.customers.remove(index);
            saveToFile();
            return true;
        } else {
            return false;
        }
    }
    
    public int getIndex(String customerId) {
       for (int i = 0; i < this.customers.size(); i++) {
           if (this.customers.get(i).getCustomerId().equals(customerId)) {
            return i;
           }
        }

      return -1;
    }
}

