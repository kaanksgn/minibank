package com.minibank.account;

import com.minibank.common.InsufficientBalanceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import java.math.BigDecimal;

public class AccountTest {
    Account account;

    @BeforeEach
    void setUp(){
        account = new Account("TR01",null,"TRY");
        account.deposit(new BigDecimal("100"));

    }

    @Test
    void withdraw_decreasesBalance(){
        account.withdraw(new BigDecimal("30"));
        assertThat(account.getBalance()).isEqualByComparingTo("70");
    }

    @Test
    void withdraw_throws_whenBalanceIsNotEnough(){
        assertThatThrownBy(()-> account.withdraw(new BigDecimal("120")))
                .isInstanceOf(InsufficientBalanceException.class);
        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("100"));
    }

    @Test
    void withdraw_fullAmount(){
        account.withdraw(new BigDecimal("100"));
        assertThat(account.getBalance()).isEqualByComparingTo(new BigDecimal("0"));
    }

    @Test
    void withdraw_negativeAmount(){
        assertThatThrownBy(()-> account.withdraw(new BigDecimal("-10")))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void deposit_zeroAmount(){
        assertThatThrownBy(()-> account.deposit(new BigDecimal("0.00")))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
