package com.minibank.account;

import com.minibank.common.ResourceNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.minibank.account.AccountDTO.*;

import java.util.concurrent.ThreadLocalRandom;

@Service
@RequiredArgsConstructor
public class AccountService {
    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    @Transactional
    public CustomerResponse createCustomer(CreateCustomerRequest req){
        Customer saved = customerRepository.save(new Customer(req.fullname()));
        return new CustomerResponse(saved.getId(),saved.getFullname());
    }

    @Transactional
    public AccountResponse openAccount(CreateAccountRequest req){
        Customer customer = customerRepository.findById(req.customerId())
                .orElseThrow(()-> new ResourceNotFoundException("Customer does not exist : "+req.customerId()) );
        Account account = new Account(generateIban(),customer,req.currency());
        accountRepository.save(account);
        return AccountResponse.from(account);

    }

    @Transactional(readOnly = true)
    public AccountResponse getAccount(Long id){
        Account account = accountRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Account does not exist > "+ id));
        return AccountResponse.from(account);
    }

    private String generateIban() {      // gerçek IBAN algoritması değil
        return "TR" + ThreadLocalRandom.current().nextLong(1_000_000_000_000_000L, 9_999_999_999_999_999L);
    }
}
