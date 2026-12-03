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
public interface AccountDAO {
    public boolean addAccount(Account newAccount);
    public List<Account> getAllAccounts();
    public List<Account> searchAccounts(String keyword);
    public boolean updateAccount(String accountId, Account updatedAccount);
    public boolean deleteAccount(String accountId);
    
}
