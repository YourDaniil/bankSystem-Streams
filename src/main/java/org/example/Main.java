package org.example;

import io.javalin.Javalin;
import org.example.Repository;
import org.example.exceptions.AccountNotFoundException;
import org.example.exceptions.TransferException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Main {
    public static Repository init() throws Exception {
        Repository repository = new Repository();
        repository.createNewAcc(BigDecimal.valueOf(111));
        repository.createNewAcc(BigDecimal.valueOf(222));
        repository.createNewAcc(BigDecimal.valueOf(333));
        repository.createNewAcc(BigDecimal.valueOf(444));
        repository.createNewAcc(BigDecimal.valueOf(555));
        return repository;
    }
    public static void main(String[] args) throws Exception {
        Repository repository = init();
        System.out.println(repository.returnAllAcc());

        Javalin app = Javalin.create().start(8080);

        app.exception(AccountNotFoundException.class, (e, ctx) -> {
            ctx.status(404);
            ctx.json(new ErrorResponseDto("Not found", e.getMessage()));
        });

        app.exception(TransferException.class, (e, ctx) -> {
            ctx.status(400);
            ctx.json(new ErrorResponseDto("Invalid data", e.getMessage()));
        });

        app.exception(Exception.class, (e, ctx) -> {
            ctx.status(500);
            ctx.json(new ErrorResponseDto("Server error", e.getMessage()));
        });

        app.get("/account/{id}", ctx -> {
            String id = ctx.pathParam("id");
            Account account = repository.findAcc(id);
            ctx.json(account);
        });

        app.get("/accounts/all", ctx -> {
            List<Account> accounts = repository.returnAllAcc();
            ctx.json(accounts);
        });

        app.post("/newAccount", ctx -> {
            // Javalin берет JSON из тела запроса и превращает в объект
            AccountDto dto = ctx.bodyAsClass(AccountDto.class);

            System.out.println("Request:");
            System.out.println("ID: " + dto.getId());
            System.out.println("Balance: " + dto.getBalance());

            repository.createNewAcc(dto.getBalance());
        });

        app.post("/transfer", ctx -> {
            TransferDto dto = ctx.bodyAsClass(TransferDto.class);

            System.out.println("Request:");
            System.out.println("From: " + dto.getIdFrom());
            System.out.println("To: " + dto.getIdTo());
            System.out.println("Amount: " + dto.getAmount());

            repository.transfer(dto.getIdFrom(), dto.getIdTo(), dto.getAmount());
        });
    }
}