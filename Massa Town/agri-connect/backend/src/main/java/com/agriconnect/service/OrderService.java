package com.agriconnect.service;

import com.agriconnect.dto.OrderDTO;
import com.agriconnect.entity.Order;
import com.agriconnect.entity.User;
import com.agriconnect.exception.EntityNotFoundException;
import com.agriconnect.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {
    
    private final OrderRepository orderRepository;
    private final ModelMapper modelMapper;
    
    public OrderDTO createOrder(OrderDTO orderDTO) {
        Order order = modelMapper.map(orderDTO, Order.class);
        Order saved = orderRepository.save(order);
        log.info("Order created: {}", saved.getId());
        return modelMapper.map(saved, OrderDTO.class);
    }
    
    public OrderDTO getOrderById(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Order not found with id: " + id));
        return modelMapper.map(order, OrderDTO.class);
    }
    
    public List<OrderDTO> getAllOrders() {
        return orderRepository.findAll().stream()
            .map(o -> modelMapper.map(o, OrderDTO.class))
            .collect(Collectors.toList());
    }
    
    public List<OrderDTO> getOrdersByUser(User user) {
        return orderRepository.findByBuyer(user).stream()
            .map(o -> modelMapper.map(o, OrderDTO.class))
            .collect(Collectors.toList());
    }
    
    public List<OrderDTO> getOrdersByStatus(String status) {
        // This method needs to be implemented in the repository
        // For now, we'll return empty list
        return List.of();
    }
}