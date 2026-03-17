package com.muskan.project.order.dto;

import com.muskan.project.order.entity.OrderStatus;

import jakarta.validation.constraints.NotNull;

public record UpdateOrderStatusRequest(@NotNull OrderStatus status) {
}

