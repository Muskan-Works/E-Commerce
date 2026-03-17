package com.muskan.project.order;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.context.WebApplicationContext;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.muskan.project.order.dto.CreateOrderRequest;
import com.muskan.project.order.dto.UpdateOrderStatusRequest;
import com.muskan.project.order.entity.OrderStatus;
import com.muskan.project.order.service.OrderService;

@SpringBootTest
class OrderControllerIT {

	@Autowired
	WebApplicationContext wac;

	MockMvc mvc;

	@Autowired
	ObjectMapper objectMapper;

	@Autowired
	OrderService orderService;

	@BeforeEach
	void setUp() {
		this.mvc = MockMvcBuilders.webAppContextSetup(wac).build();
	}

	@Test
	void create_then_get_by_id() throws Exception {
		var req = new CreateOrderRequest(List.of(
				new CreateOrderRequest.Item("SKU-1", "Item 1", new BigDecimal("10.50"), 2),
				new CreateOrderRequest.Item("SKU-2", "Item 2", new BigDecimal("5.00"), 1)));

		var createRes = mvc.perform(post("/api/orders")
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").isNotEmpty())
				.andExpect(jsonPath("$.status").value("PENDING"))
				.andExpect(jsonPath("$.items.length()").value(2))
				.andReturn()
				.getResponse()
				.getContentAsString();

		var createdId = objectMapper.readTree(createRes).get("id").asText();

		mvc.perform(get("/api/orders/{id}", createdId))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(createdId))
				.andExpect(jsonPath("$.total").value(26.00));
	}

	@Test
	void list_orders_optionally_filtered_by_status() throws Exception {
		var o1 = orderService.createOrder(List.of(new OrderService.CreateOrderItem("A", "A", new BigDecimal("1.00"), 1)));
		var o2 = orderService.createOrder(List.of(new OrderService.CreateOrderItem("B", "B", new BigDecimal("1.00"), 1)));
		orderService.updateStatus(o2.getId(), OrderStatus.SHIPPED);

		mvc.perform(get("/api/orders"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(2));

		mvc.perform(get("/api/orders").param("status", "SHIPPED"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(1))
				.andExpect(jsonPath("$[0].id").value(o2.getId().toString()))
				.andExpect(jsonPath("$[0].status").value("SHIPPED"));

		assertThat(o1.getStatus()).isEqualTo(OrderStatus.PENDING);
	}

	@Test
	void cancel_only_allowed_when_pending() throws Exception {
		var order = orderService.createOrder(List.of(new OrderService.CreateOrderItem("C", "C", new BigDecimal("2.00"), 1)));

		mvc.perform(post("/api/orders/{id}/cancel", order.getId()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.id").value(order.getId().toString()));

		var order2 = orderService.createOrder(List.of(new OrderService.CreateOrderItem("D", "D", new BigDecimal("2.00"), 1)));
		orderService.updateStatus(order2.getId(), OrderStatus.PROCESSING);

		mvc.perform(post("/api/orders/{id}/cancel", order2.getId()))
				.andExpect(status().isConflict());
	}

	@Test
	void update_status_endpoint() throws Exception {
		var order = orderService.createOrder(List.of(new OrderService.CreateOrderItem("E", "E", new BigDecimal("3.00"), 1)));

		var req = new UpdateOrderStatusRequest(OrderStatus.DELIVERED);

		mvc.perform(patch("/api/orders/{id}/status", order.getId())
				.contentType(MediaType.APPLICATION_JSON)
				.content(objectMapper.writeValueAsString(req)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("DELIVERED"));
	}

	@Test
	void background_job_moves_pending_to_processing() {
		var order = orderService.createOrder(List.of(new OrderService.CreateOrderItem("F", "F", new BigDecimal("1.00"), 1)));
		assertThat(orderService.getOrder(order.getId()).getStatus()).isEqualTo(OrderStatus.PENDING);

		int updated = orderService.autoMovePendingToProcessing();
		assertThat(updated).isGreaterThanOrEqualTo(1);
		assertThat(orderService.getOrder(order.getId()).getStatus()).isEqualTo(OrderStatus.PROCESSING);
	}
}

