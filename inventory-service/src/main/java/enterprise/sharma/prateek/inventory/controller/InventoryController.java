package enterprise.sharma.prateek.inventory.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import enterprise.sharma.prateek.inventory.dto.InventoryResponse;
import enterprise.sharma.prateek.inventory.dto.SimulationRequest;
import enterprise.sharma.prateek.inventory.service.InventoryService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/inventory")
@RequiredArgsConstructor
public class InventoryController {
	
	private static final Logger log = LoggerFactory.getLogger(InventoryController.class);

	private final InventoryService inventoryService;

	@GetMapping("/{productCode}")
	public ResponseEntity<InventoryResponse> checkAvailability(@PathVariable("productCode") String productCode) {
		
		log.info("checkAvailability request received with product code : "+productCode);
		
		InventoryResponse inventoryResponse = inventoryService.checkAvailability(productCode);
		
		log.info("Inventory Response : "+inventoryResponse);

		return ResponseEntity.ok(inventoryResponse);
	}

	@PostMapping("/simulation")
	public ResponseEntity<String> configureSimulation(@RequestBody SimulationRequest request) {
		
		log.info("configureSimulation request received : "+request);

		inventoryService.configureSimulation(request.failureEnabled(), request.delayMillis());

		return ResponseEntity.ok("Inventory simulation updated successfully");
	}

}
