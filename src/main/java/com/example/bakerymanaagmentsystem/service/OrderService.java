package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.dto.*;
import com.example.bakerymanaagmentsystem.enums.OrderStatus;
import com.example.bakerymanaagmentsystem.model.*;
import com.example.bakerymanaagmentsystem.repo.CustomerRepository;
import com.example.bakerymanaagmentsystem.repo.InventoryRepository;
import com.example.bakerymanaagmentsystem.repo.OrderRepository;
import com.example.bakerymanaagmentsystem.repo.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;
    private final InventoryRepository inventoryRepository;


    private OrderResponse mapToResponse(Order order) {

        CustomerResponse customerResponse = new CustomerResponse(
                order.getCustomer().getId(),
                order.getCustomer().getName(),
                order.getCustomer().getEmail(),
                order.getCustomer().getPhone(),
                order.getCustomer().getAddress(),
                order.getCustomer().getCreatedAt(),
                order.getCustomer().getUpdatedAt()
        );

        List<OrderItemResponse> items = order.getOrderItems()
                .stream()
                .map(item -> new OrderItemResponse(
                        item.getProduct().getId(),
                        item.getProduct().getName(),
                        item.getQuantity(),
                        item.getPrice(),
                        item.getTotalPrice()
                ))
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getOrderId(),
                order.getEmail(),
                order.getOrderType(),
                order.getAddress(),
                order.getStatus().name(),
                order.getOrderDate(),
                order.getTotalAmount(),
                customerResponse,
                items,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    public OrderService(
            CustomerRepository customerRepository,
            ProductRepository productRepository,
            OrderRepository  orderRepository,
            InventoryRepository inventoryRepository
    ){
        this.customerRepository=customerRepository;
        this.productRepository=productRepository;
        this.orderRepository=orderRepository;
        this.inventoryRepository=inventoryRepository;
    }
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {

        if (request.items() == null || request.items().isEmpty()) {
            throw new IllegalArgumentException("Order must contain at least one item");
        }

        Customer customer=customerRepository.findById(request.customerId())
                .orElseThrow(()->new RuntimeException("Customer not found"));

        Order order=new Order();
        order.setOrderId(UUID.randomUUID().toString());
        order.setCustomer(customer);

        order.setEmail(customer.getEmail());
        order.setAddress(request.address());
        order.setOrderType(request.orderType());
        order.setStatus(OrderStatus.CREATED);
        order.setOrderDate(LocalDateTime.now());
        order.setCreatedAt(LocalDateTime.now());
        order.setUpdatedAt(LocalDateTime.now());

        List<OrderItem> items=new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for(OrderItemRequest itemReq:request.items()){

            if (itemReq.quantity() <= 0) {
                throw new IllegalArgumentException("Quantity must be greater than 0");
            }

            Product product = productRepository.findById(itemReq.productId())
                    .orElseThrow(() -> new RuntimeException(
                            "Product not found with id " + itemReq.productId()));

            Inventory inventory=inventoryRepository.findByProductId(product.getId())
                    .orElseThrow(()->new RuntimeException("Inventory is not found"));

            // 🔥 STEP 1: Check stock
            if (inventory.getAvailableStock()<itemReq.quantity()){
                throw new RuntimeException("Not enough stock for " + product.getName());
            }

            // 🔥 STEP 2: Reduce stock
            inventory.setAvailableStock(
                    inventory.getAvailableStock()-itemReq.quantity()
            );

            // 🔥 STEP 3: Update product availability
            product.setAvailable(inventory.getAvailableStock()>0);

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setQuantity(itemReq.quantity());
            item.setPrice(product.getPrice());
            BigDecimal itemTotal = product.getPrice().multiply(BigDecimal.valueOf(itemReq.quantity()));
            item.setTotalPrice(itemTotal);
            item.setOrder(order);
            total = total.add(itemTotal);
            items.add(item);
        }
        order.setOrderItems(items);
        order.setTotalAmount(total);


        Order saved=orderRepository.save(order);
        return mapToResponse(saved);
    }

    @Transactional
    public OrderResponse updateOrder(OrderRequest request, Long id) {

        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (order.getStatus() == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot update delivered order");
        }

        // 🔹 Update customer
        if (request.customerId() != null) {
            Customer customer = customerRepository.findById(request.customerId())
                    .orElseThrow(() -> new RuntimeException("Customer not found"));
            order.setCustomer(customer);
            order.setEmail(customer.getEmail());
        }

        // 🔹 Simple fields
        if (request.orderType() != null) {
            order.setOrderType(request.orderType());
        }

        if (request.address() != null) {
            order.setAddress(request.address());
        }




        // 🔹 Update items (FIXED)
        if (request.items() != null && !request.items().isEmpty()) {

            for (OrderItem oldItem : order.getOrderItems()) {

                Inventory inventory = inventoryRepository
                        .findByProductId(oldItem.getProduct().getId())
                        .orElseThrow();

                inventory.setAvailableStock(
                        inventory.getAvailableStock() + oldItem.getQuantity()
                );

                // also update availability
                Product product = oldItem.getProduct();
                product.setAvailable(inventory.getAvailableStock() > 0);
            }

            order.getOrderItems().clear();

            BigDecimal total = BigDecimal.ZERO;


            for (OrderItemRequest itemReq : request.items()) {

                if (itemReq.quantity() <= 0) {
                    throw new IllegalArgumentException("Quantity must be greater than 0");
                }

                Product product = productRepository.findById(itemReq.productId())
                        .orElseThrow(() -> new RuntimeException(
                                "Product not found with id " + itemReq.productId()));

                OrderItem item = new OrderItem();
                item.setProduct(product);
                item.setQuantity(itemReq.quantity());
                item.setPrice(product.getPrice());

                BigDecimal itemTotal = product.getPrice()
                        .multiply(BigDecimal.valueOf(itemReq.quantity()));

                item.setTotalPrice(itemTotal);
                item.setOrder(order);


                Inventory inventory=inventoryRepository.findByProductId(product.getId())
                        .orElseThrow(()->new RuntimeException("Inventory is not found"));

                // 🔥 STEP 1: Check stock
                if (inventory.getAvailableStock()<itemReq.quantity()){
                    throw new RuntimeException("Not enough stock for " + product.getName());
                }

                // 🔥 STEP 2: Reduce stock
                inventory.setAvailableStock(
                        inventory.getAvailableStock()-itemReq.quantity()
                );

                // 🔥 STEP 3: Update product availability
                product.setAvailable(inventory.getAvailableStock()>0);

                total = total.add(itemTotal);

                order.getOrderItems().add(item); // ✅ IMPORTANT
            }

            order.setTotalAmount(total);
        }

        return mapToResponse(orderRepository.save(order));
    }

    public void deleteOrder(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with id " + id));

        for (OrderItem item : order.getOrderItems()) {

            Inventory inventory = inventoryRepository
                    .findByProductId(item.getProduct().getId())
                    .orElseThrow();

            inventory.setAvailableStock(
                    inventory.getAvailableStock() + item.getQuantity()
            );

            Product product = item.getProduct();
            product.setAvailable(inventory.getAvailableStock() > 0);
        }

        orderRepository.delete(order);
    }

    public ResponseEntity<List<OrderResponse>> getALlOrder() {
        List<Order> orders=orderRepository.findAll();

        List<OrderResponse> orderResponses=orders.stream()
                .map(this::mapToResponse)
                .toList();
        return ResponseEntity.ok(orderResponses);
    }
}
