package com.example.hitl.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.ai.support.ToolCallbacks;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

// The tools the AI can call.
// getAccountBalance and getInvoiceStatus are safe and run automatically.
// payVendorInvoice and transferFunds move money, so they never run until a human approves.
@Component
public class FinanceTools {

    private static final Set<String> SENSITIVE_TOOLS = Set.of("payVendorInvoice", "transferFunds");

    private final FinanceService financeService;
    private final ObjectMapper objectMapper;
    private ToolCallback[] callbacks;

    public FinanceTools(FinanceService financeService, ObjectMapper objectMapper) {
        this.financeService = financeService;
        this.objectMapper = objectMapper;
    }

    @Tool(description = "Get the current balance of a company bank account. Safe read-only lookup.")
    public String getAccountBalance(
            @ToolParam(description = "account name, for example Operating Account") String accountName) {
        return financeService.balance(accountName);
    }

    @Tool(description = "Get the amount, vendor and payment status of a vendor invoice. Safe read-only lookup.")
    public String getInvoiceStatus(
            @ToolParam(description = "invoice number, for example INV-101") String invoiceNumber) {
        return financeService.invoiceStatus(invoiceNumber);
    }

    @Tool(description = "Pay a vendor invoice from the Operating Account. This moves money and needs human approval.")
    public String payVendorInvoice(
            @ToolParam(description = "invoice number to pay, for example INV-101") String invoiceNumber) {
        return financeService.payInvoice(invoiceNumber);
    }

    @Tool(description = "Transfer money between two company accounts. This moves money and needs human approval.")
    public String transferFunds(
            @ToolParam(description = "name of the account to take money from") String fromAccount,
            @ToolParam(description = "name of the account to put money into") String toAccount,
            @ToolParam(description = "amount to transfer") double amount) {
        return financeService.transfer(fromAccount, toAccount, BigDecimal.valueOf(amount));
    }

    // ------------------------------------------------------------------
    // helpers used by the agent and approval services
    // ------------------------------------------------------------------
    public static boolean isSensitive(String toolName) {
        return SENSITIVE_TOOLS.contains(toolName);
    }

    public synchronized ToolCallback[] callbacks() {
        if (callbacks == null) {
            callbacks = ToolCallbacks.from(this);
        }
        return callbacks;
    }

    // Runs one tool by name with JSON arguments. Used after a human approves.
    public String execute(String toolName, String argumentsJson) {
        for (ToolCallback callback : callbacks()) {
            if (callback.getToolDefinition().name().equals(toolName)) {
                try {
                    return unwrap(callback.call(argumentsJson));
                } catch (Exception ex) {
                    return "FAILED: " + ex.getMessage();
                }
            }
        }
        return "FAILED: unknown tool " + toolName;
    }

    // The tool result converter returns a String as JSON text with quotes, so remove them
    private String unwrap(String raw) {
        if (raw == null) {
            return "";
        }
        try {
            return objectMapper.readValue(raw, String.class);
        } catch (Exception ex) {
            return raw;
        }
    }
}
