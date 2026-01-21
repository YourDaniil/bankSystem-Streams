package org.example;

import java.math.BigDecimal;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyTest {

    public static void main(String[] args) throws Exception {
        Repository repository = new Repository();

        // 1. Создаем два счета с балансом 1000 каждый
        BigDecimal initialBalance = BigDecimal.valueOf(1000);
        repository.createNewAcc(initialBalance);
        repository.createNewAcc(initialBalance);

        // Получаем их ID (так как мы не знаем ID заранее, берем из списка)
        var accounts = repository.returnAllAcc();
        String acc1Id = accounts.get(0).getId();
        String acc2Id = accounts.get(1).getId();

        System.out.println("Start Balance Acc1: " + accounts.get(0).getBalance());
        System.out.println("Start Balance Acc2: " + accounts.get(1).getBalance());
        System.out.println("Total money in system: " + accounts.get(0).getBalance().add(accounts.get(1).getBalance()));
        System.out.println("--------------------------------------------------");

        // 2. Нагрузка: 1000 потоков
        int threadCount = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(10);
        CountDownLatch latch = new CountDownLatch(threadCount);

        // Счетчик ошибок
        AtomicInteger errors = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadNum = i;
            executor.submit(() -> {
                try {
                    repository.transfer(acc1Id, acc2Id, BigDecimal.ONE);
                } catch (Exception e) {
                    e.printStackTrace();
                    errors.incrementAndGet();
                } finally {
                    latch.countDown();
                }
            });
        }

        // Ждем завершения всех потоков
        latch.await();
        executor.shutdown();

        // 3. Проверка
        BigDecimal finalAcc1 = repository.findAcc(acc1Id).getBalance();
        BigDecimal finalAcc2 = repository.findAcc(acc2Id).getBalance();
        BigDecimal finalTotal = finalAcc1.add(finalAcc2);

        System.out.println("--------------------------------------------------");
        System.out.println("Finish Balance Acc1: " + finalAcc1);
        System.out.println("Finish Balance Acc2: " + finalAcc2);
        System.out.println("Total money in system: " + finalTotal);
        System.out.println("Errors count: " + errors.get());

        // В системе было 2000. Мы гоняли по 1 рублю туда-сюда 1000 раз (500 туда, 500 обратно).
        // Баланс должен остаться неизменным, либо измениться симметрично (если потоков неровное кол-во),
        // НО СУММА должна быть строго 2000.

        if (finalTotal.compareTo(BigDecimal.valueOf(2000)) == 0) {
            System.out.println("\n✅ TEST PASSED: Money consistent.");
        } else {
            System.out.println("\n❌ TEST FAILED: Money disappeared or appeared from nowhere!");
        }
    }
}