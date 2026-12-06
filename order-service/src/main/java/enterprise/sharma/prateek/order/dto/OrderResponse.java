package enterprise.sharma.prateek.order.dto;

import java.time.LocalDateTime;

public record OrderResponse(

		Long orderId, String customerName, String productCode, Integer quantity, String status, LocalDateTime createdAt,
		String message

) {

}
