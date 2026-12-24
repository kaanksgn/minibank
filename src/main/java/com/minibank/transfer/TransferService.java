package com.minibank.transfer;

import com.minibank.account.Account;
import com.minibank.account.AccountRepository;
import com.minibank.common.InvalidTransferException;
import com.minibank.common.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final AccountRepository accountRepository;

    @Transactional
    public void transfer(TransferRequest req) {
        // 1) iki id aynıysa IllegalArgumentException
        if(req.fromAccountId().equals(req.toAccountId())){
            throw new InvalidTransferException("Both accounts are same");
        }
        // 2) gönderen hesabı bul, yoksa ResourceNotFoundException
        Account sender = accountRepository.findById(req.fromAccountId())
                .orElseThrow(()->new  ResourceNotFoundException("Hesap bulunamadi : "+req.fromAccountId()));

        // 3) alan hesabı bul, yoksa ResourceNotFoundException
        Account receiver = accountRepository.findById(req.toAccountId())
                .orElseThrow(()->new  ResourceNotFoundException("Hesap bulunamadi : "+req.toAccountId()));
        // 4) para birimleri farklıysa IllegalArgumentException
        if(!sender.getCurrency().equals(receiver.getCurrency())){
            throw new InvalidTransferException("Different currencies");
        }
        // 5) gönderenden çek, alana yatır
        sender.withdraw(req.amount());
        receiver.deposit(req.amount());
    }
}