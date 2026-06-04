package com.atm.storage;

import com.atm.model.Account;
import com.atm.model.BankData;
import com.atm.model.User;
import com.atm.util.SecurityUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/**
 * File-based JSON persistence for bank data.
 */
public class DataStore {
    private static final String DATA_DIR = "data";
    private static final String DATA_FILE = "bank_data.json";

    private final Path dataPath;
    private final Gson gson;
    private BankData bankData;

    public DataStore() {
        this.dataPath = Path.of(DATA_DIR, DATA_FILE);
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
                .registerTypeAdapter(LocalDate.class, new LocalDateAdapter())
                .create();
        load();
    }

    public synchronized void load() {
        try {
            if (Files.exists(dataPath)) {
                String json = Files.readString(dataPath);
                bankData = gson.fromJson(json, BankData.class);
                if (bankData == null) {
                    bankData = new BankData();
                }
            } else {
                bankData = createDefaultData();
                save();
            }
        } catch (IOException e) {
            bankData = createDefaultData();
            System.err.println("Warning: Could not load data file. Using defaults.");
        }
    }

    public synchronized void save() {
        try {
            Files.createDirectories(dataPath.getParent());
            Files.writeString(dataPath, gson.toJson(bankData));
        } catch (IOException e) {
            throw new RuntimeException("Failed to save bank data", e);
        }
    }

    public BankData getBankData() {
        return bankData;
    }

    public Optional<User> findUser(String userId) {
        return bankData.getUsers().stream()
                .filter(u -> u.getUserId().equals(userId))
                .findFirst();
    }

    public Optional<Account> findAccountByUserId(String userId) {
        if (userId == null || userId.isBlank()) {
            return Optional.empty();
        }
        String normalized = userId.trim();
        return bankData.getAccounts().stream()
                .filter(a -> a.getUserId().equals(normalized))
                .findFirst();
    }

    public Optional<Account> findAccountByNumber(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return Optional.empty();
        }
        String normalized = accountNumber.trim();
        return bankData.getAccounts().stream()
                .filter(a -> a.getAccountNumber().equalsIgnoreCase(normalized))
                .findFirst();
    }

    /**
     * Resolves recipient by User ID (e.g. 1002), account number (ACC-1002), or partial forms (acc-1002).
     */
    public Optional<Account> findRecipientAccount(String identifier) {
        if (identifier == null || identifier.isBlank()) {
            return Optional.empty();
        }
        String id = identifier.trim();

        Optional<Account> byUserId = findAccountByUserId(id);
        if (byUserId.isPresent()) {
            return byUserId;
        }

        Optional<Account> byAccount = findAccountByNumber(id);
        if (byAccount.isPresent()) {
            return byAccount;
        }

        if (id.matches("\\d{3,}")) {
            Optional<Account> byDerived = findAccountByNumber("ACC-" + id);
            if (byDerived.isPresent()) {
                return byDerived;
            }
        }

        String upper = id.toUpperCase();
        if (!upper.startsWith("ACC-") && upper.matches("ACC\\d+")) {
            return findAccountByNumber("ACC-" + upper.substring(3));
        }

        return bankData.getAccounts().stream()
                .filter(a -> a.getAccountHolderName().equalsIgnoreCase(id))
                .findFirst();
    }

    public java.util.List<Account> getAllAccounts() {
        return bankData.getAccounts();
    }

    private BankData createDefaultData() {
        BankData data = new BankData();

        User user1 = new User("1001", SecurityUtil.hashPin("1234"), "Alice Johnson");
        user1.setEmail("alice@securebank.com");
        data.getUsers().add(user1);

        Account acc1 = new Account("ACC-1001", "1001", "Alice Johnson", 50000.0);
        data.getAccounts().add(acc1);

        User user2 = new User("1002", SecurityUtil.hashPin("4321"), "Bob Smith");
        user2.setEmail("bob@securebank.com");
        data.getUsers().add(user2);

        Account acc2 = new Account("ACC-1002", "1002", "Bob Smith", 30000.0);
        data.getAccounts().add(acc2);

        User user3 = new User("1003", SecurityUtil.hashPin("5678"), "Carol Davis");
        user3.setEmail("carol@securebank.com");
        data.getUsers().add(user3);

        Account acc3 = new Account("ACC-1003", "1003", "Carol Davis", 15000.0);
        data.getAccounts().add(acc3);

        return data;
    }

    private static class LocalDateTimeAdapter extends TypeAdapter<LocalDateTime> {
        private static final DateTimeFormatter F = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

        @Override
        public void write(JsonWriter out, LocalDateTime value) throws IOException {
            out.value(value == null ? null : value.format(F));
        }

        @Override
        public LocalDateTime read(JsonReader in) throws IOException {
            String s = in.nextString();
            return s == null || s.isEmpty() ? null : LocalDateTime.parse(s, F);
        }
    }

    private static class LocalDateAdapter extends TypeAdapter<LocalDate> {
        @Override
        public void write(JsonWriter out, LocalDate value) throws IOException {
            out.value(value == null ? null : value.toString());
        }

        @Override
        public LocalDate read(JsonReader in) throws IOException {
            String s = in.nextString();
            return s == null || s.isEmpty() ? null : LocalDate.parse(s);
        }
    }
}
