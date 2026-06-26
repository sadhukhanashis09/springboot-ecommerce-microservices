package com.app.ecomapplication.order.service;


import com.app.ecomapplication.order.client.ExternalServiceClient;
import com.app.ecomapplication.order.dto.CartDTO;
import com.app.ecomapplication.order.dto.ProductDTO;
import com.app.ecomapplication.order.dto.UserDTO;
import com.app.ecomapplication.order.dto.request.OrderItemRequestDTO;
import com.app.ecomapplication.order.dto.response.OrderItemResponseDTO;
import com.app.ecomapplication.order.dto.response.OrderResponseDTO;
import com.app.ecomapplication.order.model.Order;
import com.app.ecomapplication.order.model.OrderItem;
import com.app.ecomapplication.order.model.OrderStatus;
import com.app.ecomapplication.order.repository.OrderItemRepository;
import com.app.ecomapplication.order.repository.OrderRepository;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

@Slf4j
@Service
@Transactional
public class OrderService {
    private final OrderRepository orderRepository;
    private final ExternalServiceClient externalServiceClient;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, ExternalServiceClient externalServiceClient) {
        this.orderRepository = orderRepository;
        this.externalServiceClient = externalServiceClient;
    }

    public OrderResponseDTO placeOrder(Long userId, OrderItemRequestDTO item) {
        OrderResponseDTO responseDTO = createOrder(userId, List.of(item));
        return responseDTO;
    }

    public OrderResponseDTO createOrder(Long userId, List<OrderItemRequestDTO> items) {
        log.info("Placing Order for userId: {} with {} items", userId, items.size());

        UserDTO user = externalServiceClient.getUserById(String.valueOf(userId));
        if (user == null) {
            log.error("User not found: {}", userId);
            throw new RuntimeException("User does not exist");
        }
        log.info("User validated: {} ({})", user.getFirstName(), user.getId());

        Order order = new Order();
        order.setUserId(String.valueOf(userId));
        order.setStatus(OrderStatus.PENDING);

        List<OrderItem> orderItems = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequestDTO itemRequest : items) {
            ProductDTO product = externalServiceClient.getProductById(itemRequest.getProductId());
            if (product == null) {
                log.error("Product not found: {}", itemRequest.getProductId());
                throw new RuntimeException("Product Not Found");
            }
            if (!product.getIsActive()) {
                log.error("Product is inactive: {}", itemRequest.getProductId());
                throw new RuntimeException("Product not available");
            }
            if (product.getStockQuantity() < itemRequest.getQuantity()) {
                log.error("Insufficient stock for product {}", itemRequest.getProductId());
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }
            log.info("Product details: {} (Price: {}, Stock: {})",
                    product.getName(), product.getPrice(), product.getStockQuantity());


            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(String.valueOf(product.getId()));
            orderItem.setOrder(order);
            orderItem.setProductName(product.getName());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setUnitPrice(product.getPrice());
            orderItem.setSubtotal(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));
            total = total.add(orderItem.getSubtotal());
            product.setStockQuantity(product.getStockQuantity() - orderItem.getQuantity());
            //productRepository.save(product);
            orderItems.add(orderItem);
        }

        order.setItems(orderItems);
        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);
        log.info("Order created successfully");


        log.info("Updating for Stock product..." );
        for (OrderItem item : savedOrder.getItems()) {
            log.info("Updating stock Quantity for product{}",item.getProductName());
            externalServiceClient.updateStockQuantity(
                    Long.valueOf(item.getProductId()),
                    item.getQuantity());
        }

        return mapToOrderResponseDTO(savedOrder);
    }


    public OrderResponseDTO placeOrderFromCart(Long userId) {
        CartDTO cart = externalServiceClient.getCartByUserId(String.valueOf(userId));
        if (cart==null)
        {
            throw new RuntimeException("Cart not found");
        }

        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }


        List<OrderItemRequestDTO> orderItemsFromCart = cart.getItems().stream().map(
                cartItemToOderItem -> new OrderItemRequestDTO(
                        cartItemToOderItem.getProductId(), cartItemToOderItem.getQuantity())
        ).toList();


        OrderResponseDTO responseDTO = createOrder(userId,orderItemsFromCart);


        /*for(CartItem cartItem:cart.getItems()){
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItem.setSubtotal(cartItem.getSubtotal());
            total=total.add(orderItem.getSubtotal());
            orderItems.add(orderItem);
            Product product = new Product();
            product.setStockQuantity(product.getStockQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        order.setItems(orderItems);
        order.setTotalAmount(total);
        Order savedOrder = orderRepository.save(order);

        //Decrease Stock Quantity after Order Placed */

        externalServiceClient.clearCart(String.valueOf(userId));
        //cart.getItems().clear();


        //cartRepository.save(cart);
        return responseDTO;

    }


    public List<OrderResponseDTO> getOrderByUser(Long userId) {
        List<Order> orders = orderRepository.findByUserId(userId);

        return orders.stream().map(
                this::mapToOrderResponseDTO).toList();

       /*return orders.stream()
                .map(order -> mapToOrderResponseDTO(order)).toList();*/

    }

    public OrderResponseDTO getOrderById(Long orderId) {
        return orderRepository.findById(orderId).map(
                this::mapToOrderResponseDTO
        ).orElseThrow(() -> new RuntimeException("Order Not found"));
    }

    public OrderResponseDTO cancelOrder(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new RuntimeException("Order Not found")
        );
        order.setStatus(OrderStatus.CANCELLED);



        Order cancelledOrder = orderRepository.save(order);


        for (OrderItem item : order.getItems()) {
            externalServiceClient.restoreStockQuantity(
                    item.getProductId(),item.getQuantity()
            );

        }
        return mapToOrderResponseDTO(cancelledOrder);
    }

    private OrderResponseDTO mapToOrderResponseDTO(Order savedOrder) {
        List<OrderItemResponseDTO> itemsDto = savedOrder.getItems().stream()
                .map(item -> OrderItemResponseDTO.builder()
                        .productId(Long.valueOf(item.getProductId()))
                        .productName(item.getProductName())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();
        return OrderResponseDTO.builder()
                .orderId(savedOrder.getId())
                .userId(Long.valueOf(savedOrder.getUserId()))
                .items(itemsDto)
                .totalAmount(savedOrder.getTotalAmount())
                .status(savedOrder.getStatus().name())
                .createdAt(savedOrder.getCreatedAt())
                .build();
    }


}
