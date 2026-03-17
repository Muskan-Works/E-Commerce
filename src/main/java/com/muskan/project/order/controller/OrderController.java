package com.muskan.project.order.controller;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.muskan.project.order.dto.CreateOrderRequest;
import com.muskan.project.order.dto.OrderResponse;
import com.muskan.project.order.dto.UpdateOrderStatusRequest;
import com.muskan.project.order.entity.OrderEntity;
import com.muskan.project.order.entity.OrderStatus;
import com.muskan.project.order.service.OrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

	private final OrderService orderService;

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	@PostMapping
	public ResponseEntity<OrderResponse> create(@Valid @RequestBody CreateOrderRequest req) {
		var created = orderService.createOrder(req.items().stream()
				.map(i -> new OrderService.CreateOrderItem(i.sku(), i.name(), i.unitPrice(), i.quantity()))
				.toList());
		return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
	}

	@GetMapping("/{id}")
	public OrderResponse getById(@PathVariable UUID id) {
		return toResponse(orderService.getOrder(id));
	}

	@GetMapping
	public List<OrderResponse> list(@RequestParam(required = false) OrderStatus status) {
		return orderService.listOrders(Optional.ofNullable(status)).stream().map(OrderController::toResponse).toList();
	}

	@PatchMapping("/{id}/status")
	public OrderResponse updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateOrderStatusRequest req) {
		return toResponse(orderService.updateStatus(id, req.status()));
	}

	@PostMapping("/{id}/cancel")
	public OrderResponse cancel(@PathVariable UUID id) {
		return toResponse(orderService.cancel(id));
	}

	private static OrderResponse toResponse(OrderEntity order) {
		var items = order.getItems().stream().map(i -> {
			var lineTotal = i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
			return new OrderResponse.Item(i.getId(), i.getSku(), i.getName(), i.getUnitPrice(), i.getQuantity(),
					lineTotal);
		}).toList();
		var total = items.stream().map(OrderResponse.Item::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
		return new OrderResponse(order.getId(), order.getStatus(), order.getCreatedAt(), order.getUpdatedAt(), total,
				items);
	}
}

