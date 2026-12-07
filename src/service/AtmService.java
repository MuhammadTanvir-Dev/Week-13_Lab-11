
package service;

import dao.AccountDao;
import dao.TransactionDao;
import model.Account;
import model.BankTransaction;

import java.math.BigDecimal;
import java.util.List;

public class AtmService {

    private final AccountDao accountDao = new AccountDao();
    private final TransactionDao transactionDao = new TransactionDao();

    public Account login(String number, String pin) throws Exception {
        return accountDao.login(number, pin);
    }

    public Account getAccount(int id) throws Exception {
        return accountDao.findAccount(id);
    }

    public void deposit(int id, BigDecimal amount) throws Exception {
        transactionDao.processTransaction(id, "DEPOSIT", amount);
    }

    public void withdraw(int id, BigDecimal amount) throws Exception {
        transactionDao.processTransaction(id, "WITHDRAWAL", amount);
    }

    public List<BankTransaction> getHistory(int id) throws Exception {
        return transactionDao.getTransactions(id);
    }
}
