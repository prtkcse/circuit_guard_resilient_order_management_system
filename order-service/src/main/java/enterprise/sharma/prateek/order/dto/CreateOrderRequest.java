package enterprise.sharma.prateek.order.dto;

public record CreateOrderRequest(

		String customerName, String productCode, Integer quantity

) {

}
