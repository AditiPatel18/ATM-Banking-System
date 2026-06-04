package com.atm.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Root persistence model containing all users and accounts.
 */
public class BankData {
    private List<User> users;
    private List<Account> accounts;

    public BankData() {
        this.users = new ArrayList<>();
        this.accounts = new ArrayList<>();
    }

    public List<User> getUsers() {
        return users;
    }

    public void setUsers(List<User> users) {
        this.users = users != null ? users : new ArrayList<>();
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<Account> accounts) {
        this.accounts = accounts != null ? accounts : new ArrayList<>();
    }
}
