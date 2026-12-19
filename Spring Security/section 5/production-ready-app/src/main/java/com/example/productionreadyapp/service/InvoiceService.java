package com.example.productionreadyapp.service;

import com.example.productionreadyapp.entity.Invoice;
import com.example.productionreadyapp.repository.InvoiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;

@Service
public class InvoiceService {

    private static final Logger audit = LoggerFactory.getLogger("AUDIT");
    private static final Set<String> ALLOWED_STATUS = Set.of("PENDING", "PAID", "CANCELLED");

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    @Transactional(readOnly = true)
    public List<Invoice> getAllInvoices() {
        return invoiceRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Invoice getInvoice(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Invoice not found"));
    }

    @Transactional
    public Invoice createInvoice(Invoice request, String username) {
        if (request.getInvoiceNumber() == null || request.getInvoiceNumber().isBlank()
                || request.getCustomerName() == null || request.getCustomerName().isBlank()
                || request.getAmount() == null || request.getAmount().signum() <= 0
                || request.getStatus() == null || !ALLOWED_STATUS.contains(request.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid invoice data");
        }
        if (invoiceRepository.existsByInvoiceNumber(request.getInvoiceNumber())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Invoice number already exists");
        }

        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(request.getInvoiceNumber());
        invoice.setCustomerName(request.getCustomerName());
        invoice.setAmount(request.getAmount());
        invoice.setStatus(request.getStatus());

        Invoice saved = invoiceRepository.save(invoice);
        audit.info("INVOICE_CREATED invoiceId={} by={}", saved.getId(), username);
        return saved;
    }
}
