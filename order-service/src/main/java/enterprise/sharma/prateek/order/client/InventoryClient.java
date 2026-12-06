package enterprise.sharma.prateek.order.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import enterprise.sharma.prateek.order.dto.InventoryResponse;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class InventoryClient {

	private final RestClient.Builder restClientBuilder;

	public InventoryResponse checkAvailability(String productCode) {

		return restClientBuilder.build().get().uri("http://inventory-service/api/inventory/{productCode}", productCode)
				.retrieve().body(InventoryResponse.class);
	}

}
