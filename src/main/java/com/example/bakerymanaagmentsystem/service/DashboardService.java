package com.example.bakerymanaagmentsystem.service;

import com.example.bakerymanaagmentsystem.dto.DashboardSummaryDTO;
import com.example.bakerymanaagmentsystem.enums.OrderStatus;
import com.example.bakerymanaagmentsystem.repo.*;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DashboardService {
    private final CategoryRepository categoryRepository;
    private final CustomerRepository customerRepository;
    private final InventoryRepository inventoryRepository;
    private final OrderItemRepository orderItemRepository;
    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    private final UserRepository userRepository;

    public  DashboardService(
            CategoryRepository categoryRepository,
            CustomerRepository customerRepository,
            InventoryRepository inventoryRepository,
            OrderItemRepository orderItemRepository,
            OrderRepository orderRepository,
            ProductRepository productRepository,
            UserRepository userRepository

    ){
        this.categoryRepository=categoryRepository;
        this.customerRepository=customerRepository;
        this.inventoryRepository=inventoryRepository;
        this.orderItemRepository=orderItemRepository;
        this.orderRepository=orderRepository;
        this.productRepository=productRepository;
        this.userRepository=userRepository;
    }




    @Transactional(readOnly = true)
    public DashboardSummaryDTO getSummary(){

        LocalDateTime startOfToday = LocalDate.now().atStartOfDay();

        long totalOrders=orderRepository.count();
        long pendingOrders=orderRepository.countByStatus(OrderStatus.PENDING);
        long completedOrders=orderRepository.countByStatus(OrderStatus.COMPLETED);


        BigDecimal todaysRevenue = orderRepository.calculateRevenueForPeriod(startOfToday);

        BigDecimal totalRevenue = orderRepository.calculateTotalRevenue();

        todaysRevenue = (todaysRevenue != null) ? todaysRevenue : BigDecimal.ZERO;


        totalRevenue = (totalRevenue != null) ? totalRevenue : BigDecimal.ZERO;


        long totalCustomers = customerRepository.count();
        long newCustomersToday = customerRepository.countNewCustomersToday(startOfToday);


        long totalProducts = productRepository.count();

        long lowStockCount = inventoryRepository.countLowStockItems();

        long pendingPayments = 0L;
        long failedPayments = 0L;



        return new DashboardSummaryDTO(
                totalOrders,
                pendingOrders,
                completedOrders,
                todaysRevenue,
                totalRevenue,
                totalCustomers,
                newCustomersToday,
                totalProducts,
                lowStockCount,
                pendingPayments,
                failedPayments
        );

    }

}
