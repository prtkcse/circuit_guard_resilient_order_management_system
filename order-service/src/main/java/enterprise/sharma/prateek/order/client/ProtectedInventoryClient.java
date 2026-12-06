package enterprise.sharma.prateek.order.client;

import org.springframework.stereotype.Component;

import enterprise.sharma.prateek.order.dto.InventoryResponse;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Component
@RequiredArgsConstructor
@Slf4j
public class ProtectedInventoryClient {

	private final InventoryClient inventoryClient;

	@CircuitBreaker(name = "inventoryService", fallbackMethod = "inventoryFallback")
	public InventoryResponse checkAvailability(String productCode) {

		log.info("Calling Inventory Service for {}", productCode);

		return inventoryClient.checkAvailability(productCode);
	}

	public InventoryResponse inventoryFallback(String productCode, Throwable exception) {

		log.error("Inventory circuit breaker fallback for {}: {}", productCode, exception.toString());

		throw new IllegalStateException("Inventory verification is temporarily unavailable. " + "Please retry later.");
	}

}
