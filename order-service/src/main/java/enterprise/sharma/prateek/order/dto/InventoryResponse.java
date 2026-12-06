package enterprise.sharma.prateek.order.dto;

public record InventoryResponse(

		String productCode, String productName, Integer availableQuantity, boolean available

) {

}
