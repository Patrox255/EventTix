package com.eventtix.order.dtos;

import com.eventtix.order.entities.OrderStatusEnum;
import lombok.Data;

@Data
public class GetOrdersRequest {
    private OrderStatusEnum orderStatus;
    private Double minTotalPrice;
    private Double maxTotalPrice;
    private String userOrderNumber;
    private Long minTicketsCount;
    private Long maxTicketsCount;
}
