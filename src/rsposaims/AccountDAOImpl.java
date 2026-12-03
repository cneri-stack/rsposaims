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

public class AccountDAOImpl implements AccountDAO {
    private final List<Account> accounts = new ArrayList<>();
    private static final Path DATA_FILE = Paths.get("dbacc.dat");

    public AccountDAOImpl() {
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
                    if (!(loaded.get(i) instanceof Account)) {
                        return false;
                    }
                }

                this.accounts.clear();
                for (int i = 0; i < loaded.size(); i++) {
                    this.accounts.add((Account) loaded.get(i));
                }
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return true;
    }

    public boolean saveToFile() {
        Path temp = DATA_FILE.resolveSibling("dbacc.dat.tmp");
        try {
            ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(temp));
            out.writeObject(this.accounts);
            Files.move(temp, DATA_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean addAccount(Account newAccount) {
        int index = getIndex(newAccount.getAccountId());
        if (index == -1) {
            this.accounts.add(newAccount);
            if (saveToFile()) {
                return true;
            } else {
                this.accounts.remove(newAccount);
                return false;
            }
        }
        return false;
    }

    @Override
    public List<Account> getAllAccounts() {
        return this.accounts;
    }

    @Override
    public List<Account> searchAccounts(String keyword) {
        List<Account> results = new ArrayList<>();
        String search = keyword.toLowerCase();

        for (Account acc : this.accounts) {
            if (acc.getAccountId().toLowerCase().contains(search)
                    || acc.getFirstName().toLowerCase().contains(search)
                    || acc.getLastName().toLowerCase().contains(search)
                    || acc.getPhoneNumber().toLowerCase().contains(search)) {
                results.add(acc);
            }
        }
        return results;
    }

    @Override
    public boolean updateAccount(String accountId, Account updatedAccount) {
        int index = getIndex(accountId);
        if (index > -1) {
            this.accounts.get(index).setAccountId(updatedAccount.getAccountId());
            this.accounts.get(index).setFirstName(updatedAccount.getFirstName());
            this.accounts.get(index).setLastName(updatedAccount.getLastName());
            this.accounts.get(index).setPhoneNumber(updatedAccount.getPhoneNumber());
            this.accounts.get(index).setPassword(updatedAccount.getPassword());
            saveToFile();
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteAccount(String accountId) {
        int index = getIndex(accountId);
        if (index > -1) {
            this.accounts.remove(index);
            saveToFile();
            return true;
        }
        return false;
    }

    public int getIndex(String accountId) {
        for (int i = 0; i < this.accounts.size(); i++) {
            if (this.accounts.get(i).getAccountId().equals(accountId)) {
                return i;
            }
        }
        return -1;
    }
}
