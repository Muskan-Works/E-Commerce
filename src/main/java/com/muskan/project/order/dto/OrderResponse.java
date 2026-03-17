package com.muskan.project.order.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.muskan.project.order.entity.OrderStatus;

public record OrderResponse(
		UUID id,
		OrderStatus status,
		Instant createdAt,
		Instant updatedAt,
		BigDecimal total,
		List<Item> items) {

	public record Item(
			Long id,
			String sku,
			String name,
			BigDecimal unitPrice,
			int quantity,
			BigDecimal lineTotal) {
	}
}

