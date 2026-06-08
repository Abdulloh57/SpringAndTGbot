package library.uz.dto;

import library.uz.model.OrderStatus;
import lombok.Data;

@Data
public class OrderStatusDto {
    private OrderStatus status;
}