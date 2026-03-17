package com.muskan.project.order.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.muskan.project.exception.ConflictException;
import com.muskan.project.exception.NotFoundException;
import com.muskan.project.order.entity.OrderEntity;
import com.muskan.project.order.entity.OrderItemEntity;
import com.muskan.project.order.entity.OrderStatus;
import com.muskan.project.order.repository.OrderRepository;

@Service
public class OrderService {

	private final OrderRepository orderRepository;

	public OrderService(OrderRepository orderRepository) {
		this.orderRepository = orderRepository;
	}

	@Transactional
	public OrderEntity createOrder(List<CreateOrderItem> items) {
		if (items == null || items.isEmpty()) {
			throw new IllegalArgumentException("items must not be empty");
		}

		var order = new OrderEntity();
		for (var item : items) {
			validateItem(item);
			var entity = new OrderItemEntity();
			entity.setSku(item.sku());
			entity.setName(item.name());
			entity.setUnitPrice(item.unitPrice());
			entity.setQuantity(item.quantity());
			order.addItem(entity);
		}

		return orderRepository.save(order);
	}

	@Transactional(readOnly = true)
	public OrderEntity getOrder(UUID id) {
		return orderRepository.findById(id).orElseThrow(() -> new NotFoundException("Order not found: " + id));
	}

	@Transactional(readOnly = true)
	public List<OrderEntity> listOrders(Optional<OrderStatus> status) {
		return status.map(orderRepository::findAllByStatus).orElseGet(orderRepository::findAll);
	}

	@Transactional
	public OrderEntity updateStatus(UUID id, OrderStatus newStatus) {
		if (newStatus == null) {
			throw new IllegalArgumentException("newStatus must not be null");
		}
		var order = getOrder(id);
		order.setStatus(newStatus);
		return order;
	}

	@Transactional
	public OrderEntity cancel(UUID id) {
		var order = getOrder(id);
		if (order.getStatus() != OrderStatus.PENDING) {
			throw new ConflictException("Only PENDING orders can be cancelled");
		}
		orderRepository.delete(order);
		return order;
	}

	@Transactional
	public int autoMovePendingToProcessing() {
		var pending = orderRepository.findAllByStatus(OrderStatus.PENDING);
		for (var o : pending) {
			o.setStatus(OrderStatus.PROCESSING);
		}
		return pending.size();
	}

	private static void validateItem(CreateOrderItem item) {
		if (item == null) {
			throw new IllegalArgumentException("item must not be null");
		}
		if (isBlank(item.sku())) {
			throw new IllegalArgumentException("item.sku must not be blank");
		}
		if (isBlank(item.name())) {
			throw new IllegalArgumentException("item.name must not be blank");
		}
		if (item.unitPrice() == null || item.unitPrice().compareTo(BigDecimal.ZERO) <= 0) {
			throw new IllegalArgumentException("item.unitPrice must be > 0");
		}
		if (item.quantity() <= 0) {
			throw new IllegalArgumentException("item.quantity must be > 0");
		}
	}

	private static boolean isBlank(String s) {
		return s == null || s.trim().isEmpty();
	}

	public record CreateOrderItem(String sku, String name, BigDecimal unitPrice, int quantity) {
	}
}

