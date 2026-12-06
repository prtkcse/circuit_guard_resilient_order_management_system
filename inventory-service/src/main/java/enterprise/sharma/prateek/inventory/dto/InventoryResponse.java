package enterprise.sharma.prateek.inventory.dto;

public record InventoryResponse(

		String productCode, String productName, Integer availableQuantity, boolean available

) {}
