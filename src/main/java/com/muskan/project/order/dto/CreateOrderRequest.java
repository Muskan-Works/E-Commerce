package com.muskan.project.order.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOrderRequest(
		@NotEmpty @Valid List<Item> items) {

	public record Item(
			@NotBlank String sku,
			@NotBlank String name,
			@NotNull @Positive BigDecimal unitPrice,
			@Positive int quantity) {
	}
}

