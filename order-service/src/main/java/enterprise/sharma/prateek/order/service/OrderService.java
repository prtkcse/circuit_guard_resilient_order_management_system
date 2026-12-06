package enterprise.sharma.prateek.order.service;

import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import enterprise.sharma.prateek.order.client.InventoryClient;
import enterprise.sharma.prateek.order.client.ProtectedInventoryClient;
import enterprise.sharma.prateek.order.dto.CreateOrderRequest;
import enterprise.sharma.prateek.order.dto.InventoryResponse;
import enterprise.sharma.prateek.order.dto.OrderResponse;
import enterprise.sharma.prateek.order.entity.CustomerOrder;
import enterprise.sharma.prateek.order.repository.OrderRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

	private static final String INVENTORY_CIRCUIT = "inventoryService";

	private final ProtectedInventoryClient protectedInventoryClient;
	private final OrderRepository orderRepository;

	@Transactional
	public OrderResponse createOrder(CreateOrderRequest request) {

		if (request.customerName() == null || request.customerName().isBlank() || request.productCode() == null
				|| request.productCode().isBlank() || request.quantity() == null || request.quantity() <= 0) {

			throw new IllegalArgumentException("Valid customer, product and quantity are required");
		}

		InventoryResponse inventory = protectedInventoryClient.checkAvailability(request.productCode());

		if (!inventory.available() || inventory.availableQuantity() < request.quantity()) {

			throw new IllegalStateException("Insufficient inventory for product: " + request.productCode());
		}

		CustomerOrder order = CustomerOrder.builder().customerName(request.customerName())
				.productCode(request.productCode()).quantity(request.quantity()).status("CONFIRMED")
				.createdAt(LocalDateTime.now()).build();

		CustomerOrder savedOrder = orderRepository.save(order);

		return toResponse(savedOrder, "Order successfully confirmed");
	}

	private OrderResponse toResponse(CustomerOrder order, String message) {

		return new OrderResponse(order.getId(), order.getCustomerName(), order.getProductCode(), order.getQuantity(),
				order.getStatus(), order.getCreatedAt(), message);
	}

}
