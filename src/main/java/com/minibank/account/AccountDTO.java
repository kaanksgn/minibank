package com.minibank.account;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public final class AccountDTO {
    private AccountDTO(){}

    public record CreateCustomerRequest(@NotBlank String fullname){}

    public record CustomerResponse(Long id,String fullname){}

    public record CreateAccountRequest(@NotNull Long customerId, @NotNull @Pattern(regexp = "TRY|USD|EUR")String currency){}

    public record AccountResponse(Long id, String iban, BigDecimal balance, String currency){
        static AccountResponse from(Account a){
            return new AccountResponse(a.getId(),a.getIban(),a.getBalance(), a.getCurrency());
        }

    }


}
