import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ATMSimulator {
    public static void main(String[] args) {
        ATM atm = new ATM();
        Random random = new Random();
        ExecutorService executor = Executors.newFixedThreadPool(5); // 5 користувачів одночасно

        // Симуляція 5 користувачів
        for (int i = 1; i <= 5; i++) {
            final int userId = i;
            executor.submit(() -> {
                String accountId = atm.openAccount(userId);
                System.out.println("Користувач " + userId + " відкрив рахунок " + accountId);

                // Симуляція операцій
                for (int op = 0; op < 3; op++) {
                    int action = random.nextInt(2); // 0 - поповнити, 1 - зняти
                    double amount = random.nextDouble() * 2000 + 100; // від 100 до 2100

                    if (action == 0) {
                        atm.deposit(accountId, amount);
                    } else {
                        atm.withdraw(accountId, amount);
                    }
                }

                atm.closeAccount(accountId, userId);
            });
        }

        executor.shutdown();
        try {
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        System.out.println("Симуляція завершена.");
    }
}

class ATM {
    private Map<String, Double> accounts = new HashMap<>(); // рахунок ID → баланс
    private int accountCounter = 0;
    private static final double MAX_WITHDRAW = 1000.0;
    private PrintWriter logger;

    public ATM() {
        try {
            logger = new PrintWriter(new FileWriter("atm_log.txt", true));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private synchronized void log(String message) {
        String timestamp = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        logger.println(timestamp + " - " + message);
        logger.flush();
        System.out.println(timestamp + " - " + message);
    }

    public synchronized String openAccount(int userId) {
        String accountId = "ACC" + (++accountCounter);
        accounts.put(accountId, 0.0);
        log("Користувач " + userId + " відкрив рахунок " + accountId);
        return accountId;
    }

    public synchronized void closeAccount(String accountId, int userId) {
        if (accounts.containsKey(accountId)) {
            double balance = accounts.remove(accountId);
            log("Користувач " + userId + " закрив рахунок " + accountId + ". Залишок: " + balance);
        } else {
            log("Помилка: Рахунок " + accountId + " не існує для користувача " + userId);
        }
    }

    public synchronized void withdraw(String accountId, double amount) {
        if (accounts.containsKey(accountId)) {
            double balance = accounts.get(accountId);
            if (amount > MAX_WITHDRAW) {
                log("Помилка: Перевищено ліміт зняття (" + amount + " > " + MAX_WITHDRAW + ") для рахунку " + accountId);
            } else if (amount > balance) {
                log("Помилка: Недостатньо коштів на рахунку " + accountId + " (" + amount + " > " + balance + ")");
            } else {
                accounts.put(accountId, balance - amount);
                log("Знято " + amount + " з рахунку " + accountId + ". Новий баланс: " + (balance - amount));
            }
        } else {
            log("Помилка: Рахунок " + accountId + " не існує");
        }
    }

    public synchronized void deposit(String accountId, double amount) {
        if (accounts.containsKey(accountId)) {
            double balance = accounts.get(accountId);
            accounts.put(accountId, balance + amount);
            log("Поповнено " + amount + " на рахунок " + accountId + ". Новий баланс: " + (balance + amount));
        } else {
            log("Помилка: Рахунок " + accountId + " не існує");
        }
    }
}