package com.example.foodordering.service;

import com.example.foodordering.entity.FoodOrder;
import com.example.foodordering.entity.MenuItem;
import com.example.foodordering.entity.User;
import com.example.foodordering.repository.FoodOrderRepository;
import com.example.foodordering.repository.MenuItemRepository;
import com.example.foodordering.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@Service
public class OrderService {

    private final FoodOrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;
    private final UserRepository userRepository;

    public OrderService(FoodOrderRepository orderRepository,
                        MenuItemRepository menuItemRepository,
                        UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
        this.userRepository = userRepository;
    }

    // ---------- CUSTOMER ----------
    public FoodOrder placeOrder(String customerEmail, Long menuItemId, int quantity) {
        User customer = getUser(customerEmail);
        MenuItem item = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu item not found"));

        FoodOrder order = new FoodOrder();
        order.setCustomer(customer);
        order.setMenuItem(item);
        order.setQuantity(quantity);
        order.setTotalPrice(item.getPrice().multiply(BigDecimal.valueOf(quantity)));
        order.setStatus("PLACED");
        return orderRepository.save(order);
    }

    // a customer sees ONLY his own orders
    public List<FoodOrder> getCustomerOrders(String customerEmail) {
        return orderRepository.findByCustomer(getUser(customerEmail));
    }

    // ---------- RESTAURANT ----------
    // a restaurant sees ONLY orders for its own menu items
    public List<FoodOrder> getRestaurantOrders(String restaurantEmail) {
        return orderRepository.findByMenuItemRestaurant(getUser(restaurantEmail));
    }

    @Transactional
    public FoodOrder acceptOrder(String restaurantEmail, Long orderId) {
        User restaurant = getUser(restaurantEmail);
        FoodOrder order = getOrder(orderId);

        if (!order.getMenuItem().getRestaurant().getId().equals(restaurant.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This order belongs to another restaurant");
        }
        if (!"PLACED".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is already " + order.getStatus());
        }

        order.setStatus("ACCEPTED");
        return orderRepository.save(order);
    }

    // ---------- DELIVERY PARTNER ----------
    public List<FoodOrder> getAvailableForDelivery() {
        return orderRepository.findByStatusAndDeliveryPartnerIsNull("ACCEPTED");
    }

    @Transactional
    public FoodOrder pickUpOrder(String partnerEmail, Long orderId) {
        User partner = getUser(partnerEmail);
        FoodOrder order = getOrder(orderId);

        if (!"ACCEPTED".equals(order.getStatus()) || order.getDeliveryPartner() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is not available for pickup");
        }

        order.setDeliveryPartner(partner);
        order.setStatus("OUT_FOR_DELIVERY");
        return orderRepository.save(order);
    }

    @Transactional
    public FoodOrder deliverOrder(String partnerEmail, Long orderId) {
        User partner = getUser(partnerEmail);
        FoodOrder order = getOrder(orderId);

        if (order.getDeliveryPartner() == null || !order.getDeliveryPartner().getId().equals(partner.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This order is not assigned to you");
        }
        if (!"OUT_FOR_DELIVERY".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order is " + order.getStatus());
        }

        order.setStatus("DELIVERED");
        return orderRepository.save(order);
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private FoodOrder getOrder(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + id));
    }
}
