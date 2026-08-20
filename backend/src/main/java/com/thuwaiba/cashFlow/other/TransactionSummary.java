package com.thuwaiba.cashFlow.other;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TransactionSummary {
    private Double totalInBD = 0.0;
    private Double totalOutBD = 0.0;
    private Double totalIn = 0.0;
    private Double totalOut = 0.0;
    private int transactionNumber = 0;

    public TransactionSummary(Double totalInBD, Double totalOutBD, Double totalIn, Double totalOut, int transactionNumber) {
        this.totalInBD = totalInBD;
        this.totalOutBD = totalOutBD;
        this.totalIn = totalIn;
        this.totalOut = totalOut;
        this.transactionNumber = transactionNumber;
    }

    public TransactionSummary(Double totalInBD, Double totalOutBD, Double totalIn, Double totalOut, Long transactionNumber) {
        this(totalInBD, totalOutBD, totalIn, totalOut, transactionNumber == null ? 0 : transactionNumber.intValue());
    }

    public Double getBalanceBD() {
        return totalInBD - totalOutBD;
    }

    public Double getBalance() {
        return totalIn - totalOut;
    }

    public Double getBalanceCD() {
        return getBalanceBD() + getBalance();
    }
}
