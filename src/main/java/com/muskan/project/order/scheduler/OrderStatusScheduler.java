package com.muskan.project.order.scheduler;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.muskan.project.order.service.OrderService;

@Component
public class OrderStatusScheduler {

	private static final Logger log = LoggerFactory.getLogger(OrderStatusScheduler.class);

	private final OrderService orderService;

	public OrderStatusScheduler(OrderService orderService) {
		this.orderService = orderService;
	}

	@Scheduled(cron = "0 */5 * * * *")
	public void movePendingToProcessing() {
		int updated = orderService.autoMovePendingToProcessing();
		if (updated > 0) {
			log.info("Auto-updated {} orders from PENDING to PROCESSING", updated);
		}
	}
}

