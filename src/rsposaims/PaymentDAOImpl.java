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
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author User
 */
public class PaymentDAOImpl implements PaymentDAO {
    private final List<Payment> payments = new ArrayList<>();
    private static final Path DATA_FILE = Paths.get("dbpayment.dat");

    public PaymentDAOImpl() {
        loadFromFile();
    }

    public boolean loadFromFile() {
        if (Files.exists(DATA_FILE)) {
            try {
                ObjectInputStream in = new ObjectInputStream(Files.newInputStream(DATA_FILE));
                Object stored = in.readObject();

                if (!(stored instanceof ArrayList<?>)) {
                    return false;
                }
                
                ArrayList<?> loaded = (ArrayList<?>) stored;
                for (int i = 0; i < loaded.size(); i++) {
                    if (!(loaded.get(i) instanceof Payment)) {
                        return false;
                    }
                }

                this.payments.clear();
                for (int i = 0; i < loaded.size(); i++) {
                    this.payments.add((Payment) loaded.get(i));
                }
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }
    
    public boolean saveToFile() {
        Path temp = DATA_FILE.resolveSibling("dbpayment.dat.tmp");
        try {
            ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp));
            out.writeObject(this.payments);
            Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean addPayment(Payment newPayment) {
        if (getIndex(newPayment.getPaymentId()) == -1) {
            this.payments.add(newPayment);
            saveToFile();
            return true;
        }
        return false;
    }

    public List<Payment> getAllPayments() {
        return this.payments;
    }   
    
    public List<Payment> searchPayments(String keyword) {
        List<Payment> results = new ArrayList<>();
        String search = keyword.toLowerCase();

        for (Payment p : this.payments) {
            if (p.getPaymentId().toLowerCase().contains(search)
                    || p.getTransactionId().toLowerCase().contains(search)
                    || p.getCustomerId().toLowerCase().contains(search)
                    || String.valueOf(p.getBalance()).contains(search)
                    || String.valueOf(p.getPaid()).contains(search)
                    || String.valueOf(p.getRemaining()).contains(search)) {
                results.add(p);
            }
        }
        return results;
    }
    
    public int getIndex(String paymentId) {
        for (int i = 0; i < this.payments.size(); i++) {
            if (this.payments.get(i).getPaymentId().equals(paymentId)) {
                return i;
            }
        }
        return -1;
    }
}
