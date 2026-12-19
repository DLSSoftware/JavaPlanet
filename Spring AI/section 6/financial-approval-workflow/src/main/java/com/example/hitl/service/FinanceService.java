package com.example.hitl.service;

import com.example.hitl.entity.Account;
import com.example.hitl.entity.Invoice;
import com.example.hitl.repository.AccountRepository;
import com.example.hitl.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

// The real business operations. Methods return a text message that starts with FAILED when something is wrong.
@Service
public class FinanceService {

    private static final String OPERATING_ACCOUNT = "Operating Account";

    private final AccountRepository accountRepository;
    private final InvoiceRepository invoiceRepository;

    public FinanceService(AccountRepository accountRepository, InvoiceRepository invoiceRepository) {
        this.accountRepository = accountRepository;
        this.invoiceRepository = invoiceRepository;
    }

    public String balance(String accountName) {
        return accountRepository.findByNameIgnoreCase(accountName)
                .map(a -> a.getName() + " balance is " + a.getBalance())
                .orElse("FAILED: account '" + accountName + "' not found");
    }

    public String invoiceStatus(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumberIgnoreCase(invoiceNumber)
                .map(i -> "Invoice " + i.getInvoiceNumber() + " from " + i.getVendorName()
                        + " amount " + i.getAmount() + " status " + i.getStatus())
                .orElse("FAILED: invoice '" + invoiceNumber + "' not found");
    }

    public BigDecimal invoiceAmount(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumberIgnoreCase(invoiceNumber)
                .map(Invoice::getAmount)
                .orElse(BigDecimal.ZERO);
    }

    @Transactional
    public String payInvoice(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumberIgnoreCase(invoiceNumber).orElse(null);
        if (invoice == null) {
            return "FAILED: invoice '" + invoiceNumber + "' not found";
        }
        if ("PAID".equals(invoice.getStatus())) {
            return "FAILED: invoice " + invoice.getInvoiceNumber() + " is already paid";
        }
        Account operating = accountRepository.findByNameIgnoreCase(OPERATING_ACCOUNT).orElse(null);
        if (operating == null) {
            return "FAILED: operating account not found";
        }
        if (operating.getBalance().compareTo(invoice.getAmount()) < 0) {
            return "FAILED: not enough balance in " + OPERATING_ACCOUNT;
        }
        operating.setBalance(operating.getBalance().subtract(invoice.getAmount()));
        invoice.setStatus("PAID");
        accountRepository.save(operating);
        invoiceRepository.save(invoice);
        return "Invoice " + invoice.getInvoiceNumber() + " paid to " + invoice.getVendorName()
                + ". Amount " + invoice.getAmount() + ". New " + OPERATING_ACCOUNT + " balance "
                + operating.getBalance();
    }

    @Transactional
    public String transfer(String fromName, String toName, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            return "FAILED: amount must be greater than zero";
        }
        Account from = accountRepository.findByNameIgnoreCase(fromName).orElse(null);
        Account to = accountRepository.findByNameIgnoreCase(toName).orElse(null);
        if (from == null || to == null) {
            return "FAILED: source or target account not found";
        }
        if (from.getId().equals(to.getId())) {
            return "FAILED: source and target account are the same";
        }
        if (from.getBalance().compareTo(amount) < 0) {
            return "FAILED: not enough balance in " + from.getName();
        }
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepository.save(from);
        accountRepository.save(to);
        return "Transferred " + amount + " from " + from.getName() + " to " + to.getName();
    }

    public List<Account> accounts() {
        return accountRepository.findAll();
    }

    public List<Invoice> invoices() {
        return invoiceRepository.findAll();
    }
}
