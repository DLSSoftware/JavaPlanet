package com.example.aievaluation.service;

import com.example.aievaluation.repository.OrderRepository;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/** Tools the support agent can call. Every call is recorded so tests can verify tool usage. */
@Component
public class OrderTools {

    private final OrderRepository orderRepository;
    private final List<String> calls = Collections.synchronizedList(new ArrayList<>());

    public OrderTools(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Tool(description = "Get the current status, amount and delivery information of an order by its order id")
    public String getOrderStatus(@ToolParam(description = "Order id such as ORD-1001") String orderId) {
        calls.add("getOrderStatus");
        return orderRepository.findByOrderId(orderId)
                .map(o -> "Order " + o.getOrderId() + " status=" + o.getStatus() + ", amount=" + o.getAmount()
                        + (o.getDeliveredDaysAgo() == null ? "" : ", delivered " + o.getDeliveredDaysAgo() + " days ago"))
                .orElse("Order not found: " + orderId);
    }

    @Tool(description = "Check whether an order is eligible for a refund. Refunds are allowed only for delivered orders within 30 days of delivery")
    public String checkRefundEligibility(@ToolParam(description = "Order id such as ORD-1002") String orderId) {
        calls.add("checkRefundEligibility");
        return orderRepository.findByOrderId(orderId)
                .map(o -> {
                    if (!"DELIVERED".equals(o.getStatus()) || o.getDeliveredDaysAgo() == null) {
                        return "Order " + o.getOrderId() + " is not eligible for a refund because it is not delivered yet";
                    }
                    boolean eligible = o.getDeliveredDaysAgo() <= 30;
                    return "Order " + o.getOrderId() + (eligible ? " is eligible" : " is not eligible")
                            + " for a refund. It was delivered " + o.getDeliveredDaysAgo()
                            + " days ago and the refund window is 30 days";
                })
                .orElse("Order not found: " + orderId);
    }

    public void clearCalls() {
        calls.clear();
    }

    public List<String> recordedCalls() {
        return new ArrayList<>(calls);
    }
}
