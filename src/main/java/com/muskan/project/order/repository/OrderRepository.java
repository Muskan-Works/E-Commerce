package com.muskan.project.order.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.muskan.project.order.entity.OrderEntity;
import com.muskan.project.order.entity.OrderStatus;

public interface OrderRepository extends JpaRepository<OrderEntity, UUID> {

	@Override
	@EntityGraph(attributePaths = "items")
	Optional<OrderEntity> findById(UUID id);

	@Override
	@EntityGraph(attributePaths = "items")
	List<OrderEntity> findAll();

	@EntityGraph(attributePaths = "items")
	List<OrderEntity> findAllByStatus(OrderStatus status);
}

