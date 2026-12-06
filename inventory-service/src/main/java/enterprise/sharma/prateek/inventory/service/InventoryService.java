package enterprise.sharma.prateek.inventory.service;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Service;

import enterprise.sharma.prateek.inventory.dto.InventoryResponse;
import enterprise.sharma.prateek.inventory.entity.Inventory;
import enterprise.sharma.prateek.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InventoryService {

	private final InventoryRepository inventoryRepository;

	private final AtomicBoolean failureEnabled = new AtomicBoolean(false);

	private final AtomicLong delayMillis = new AtomicLong(0);

	public InventoryResponse checkAvailability(String productCode) {

		if (failureEnabled.get()) {
			throw new IllegalStateException("Simulated Inventory Service failure");
		}

		simulateDelay();

		Inventory inventory = inventoryRepository.findByProductCode(productCode)
				.orElseThrow(() -> new IllegalArgumentException("Product not found: " + productCode));

		boolean available = inventory.getAvailableQuantity() > 0;

		return new InventoryResponse(inventory.getProductCode(), inventory.getProductName(),
				inventory.getAvailableQuantity(), available);
	}

	public void configureSimulation(boolean failure, long delay) {

		if (delay < 0 || delay > 60000) {
			throw new IllegalArgumentException("Delay must be between 0 and 60000 milliseconds");
		}

		failureEnabled.set(failure);
		delayMillis.set(delay);
	}

	private void simulateDelay() {
		try {
			Thread.sleep(delayMillis.get());
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Inventory request interrupted", exception);
		}
	}

}
