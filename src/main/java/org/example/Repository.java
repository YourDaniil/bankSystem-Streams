package org.example;

import org.example.exceptions.AccountNotFoundException;
import org.example.exceptions.TransferException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class Repository {
     private final ConcurrentHashMap<String, Account> accounts = new ConcurrentHashMap<>();

     public void createNewAcc(BigDecimal amount) throws Exception{
         /// используем putIfAbsent, чтобы избежать коллизии:
         /// вернет null, если такого ключа еще не было
         /// вернет объект, если был
         Account account;
         do {
             account = new Account(amount);
         } while (accounts.putIfAbsent(account.getId(), account) != null);
     }

    /// необходимо это реализовать с помощью локов
    /// во избежании deadlock'ов сделаем так:
    /// из двух аккаунтов будем сначала блокировать тот, у которого больший id
    /// а затем уже оставшиеся
    ///
    /// "Почему здесь вообще нужны локи?"
    /// потому что если не использовать локи, то между этим операциями есть место,
    /// куда может вклиниться еще один поток и испортить всю малину
    void transfer(String idFrom, String idTo, BigDecimal amount) {
        if (idFrom.equals(idTo)) throw new TransferException("You can't transfer money from yourself to yourself!");

        Account from = findAcc(idFrom);
        Account to = findAcc(idTo);

        Account firstLock, secondLock;
        if (from.getId().compareTo(to.getId()) >= 0) {
            firstLock = from;
            secondLock = to;
        } else {
            firstLock = to;
            secondLock = from;
        }

        synchronized (firstLock) {
            synchronized (secondLock) {
                from.withdraw(amount);
                to.deposit(amount);
            }
        }
    }

     public Account findAcc(String id) {
        Account account = accounts.get(id);
        if (account == null) throw new AccountNotFoundException("Account not found");
        return account;
     }

     public List<Account> returnAllAcc(){
         return new ArrayList<>(accounts.values());
     }
}
