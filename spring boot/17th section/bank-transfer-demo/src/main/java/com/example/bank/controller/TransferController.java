package com.example.bank.controller;

import com.example.bank.entity.TransferRecord;
import com.example.bank.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/transfers")
public class TransferController {

    private final TransferService transferService;

    public TransferController(TransferService transferService) {
        this.transferService = transferService;
    }

    // Request body for all transfer URLs:
    // { "fromAccount": "ACC1001", "toAccount": "ACC1002", "amount": 2000, "failureMode": "NONE" }
    // failureMode: NONE | AFTER_DEBIT_RUNTIME | AFTER_DEBIT_CHECKED

    // 1. Correct transaction (rolls back on any exception)
    @PostMapping
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> request) {
        return perform(request, transferService::transfer);
    }

    // 2. No transaction at all
    @PostMapping("/without-transaction")
    public ResponseEntity<?> withoutTransaction(@RequestBody Map<String, Object> request) {
        return perform(request, transferService::transferWithoutTransaction);
    }

    // 3. Plain @Transactional - commits on a checked exception
    @PostMapping("/default-rollback-rules")
    public ResponseEntity<?> defaultRules(@RequestBody Map<String, Object> request) {
        return perform(request, transferService::transferDefaultRules);
    }

    // 4. Manual rollback with setRollbackOnly() when the amount is above the limit
    @PostMapping("/with-limit")
    public ResponseEntity<?> withLimit(@RequestBody Map<String, Object> request) {
        return perform(request, transferService::transferWithLimit);
    }

    @GetMapping
    public List<TransferRecord> history() {
        return transferService.history();
    }

    // ------------------------------------------------------------------

    @FunctionalInterface
    private interface TransferCall {
        Object run(String from, String to, BigDecimal amount, String failureMode) throws Exception;
    }

    // Runs one transfer and always returns the balances afterwards, so the effect of commit / rollback is visible
    private ResponseEntity<?> perform(Map<String, Object> request, TransferCall call) {
        Map<String, Object> response = new LinkedHashMap<>();
        HttpStatus status;
        try {
            String from = String.valueOf(request.get("fromAccount"));
            String to = String.valueOf(request.get("toAccount"));
            BigDecimal amount = new BigDecimal(String.valueOf(request.get("amount")));
            String mode = request.get("failureMode") == null ? "NONE" : String.valueOf(request.get("failureMode"));

            response.put("result", call.run(from, to, amount, mode));
            status = HttpStatus.OK;
        } catch (IllegalArgumentException ex) {          // includes NumberFormatException
            response.put("error", ex.getMessage());
            status = HttpStatus.BAD_REQUEST;
        } catch (IllegalStateException ex) {
            response.put("error", ex.getMessage());
            status = HttpStatus.CONFLICT;
        } catch (Exception ex) {
            response.put("error", ex.getMessage());
            status = HttpStatus.INTERNAL_SERVER_ERROR;
        }
        response.put("balancesNow", transferService.balances());
        return ResponseEntity.status(status).body(response);
    }
}
