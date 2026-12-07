
package model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class BankTransaction {

    private final int transactionId;
    private final Timestamp transactionTime;
    private final String transactionType;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;

    public BankTransaction(int transactionId, Timestamp transactionTime,
                           String transactionType, BigDecimal amount,
                           BigDecimal balanceAfter) {

        this.transactionId = transactionId;
        this.transactionTime = transactionTime;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public Timestamp getTransactionTime() {
        return transactionTime;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getBalanceAfter() {
        return balanceAfter;
    }
}
