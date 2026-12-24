package com.minibank.transfer;

import com.minibank.account.Account;
import com.minibank.account.AccountRepository;
import com.minibank.common.InsufficientBalanceException;
import com.minibank.common.InvalidTransferException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.assertj.core.api.Assertions.*;
import java.math.BigDecimal;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class TransferServiceTest {
    @Mock
    AccountRepository accountRepository;
    @InjectMocks
    TransferService transferService;

    @Test
    void transfer_movesMoney(){
        Account sender = accountWith("100","TRY");
        Account receiver = accountWith("20","TRY");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(receiver));

        transferService.transfer(new TransferRequest(1L,2L,new BigDecimal("30")));

        assertThat(sender.getBalance()).isEqualByComparingTo("70");
        assertThat(receiver.getBalance()).isEqualByComparingTo("50");

    }

    @Test
    void transfer_withDifferentCurrencies(){
        Account sender = accountWith("100","USD");
        Account receiver = accountWith("20","TRY");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(receiver));



        assertThatThrownBy(()-> transferService.transfer(new TransferRequest(1L,2L,new BigDecimal("30"))))
                .isInstanceOf(InvalidTransferException.class);

        assertThat(sender.getBalance()).isEqualByComparingTo("100");
        assertThat(receiver.getBalance()).isEqualByComparingTo("20");

    }

    @Test
    void transfer_notEnoughBalance(){
        Account sender = accountWith("100","TRY");
        Account receiver = accountWith("20","TRY");

        when(accountRepository.findById(1L)).thenReturn(Optional.of(sender));
        when(accountRepository.findById(2L)).thenReturn(Optional.of(receiver));

        assertThatThrownBy(()-> transferService.transfer(new TransferRequest(1L,2L,new BigDecimal("200"))))
                .isInstanceOf(InsufficientBalanceException.class);

        assertThat(sender.getBalance()).isEqualByComparingTo("100");
        assertThat(receiver.getBalance()).isEqualByComparingTo("20");

    }

    @Test
    void transfer_intoSameAccount(){
        assertThatThrownBy(()-> transferService.transfer(new TransferRequest(1L,1L,new BigDecimal("200"))))
                .isInstanceOf(InvalidTransferException.class);
        verifyNoInteractions(accountRepository);
    }


    private Account accountWith(String balance, String currency) {
        Account account = new Account("TR-TEST", null, currency);
        account.deposit(new BigDecimal(balance));
        return account;
    }
}
