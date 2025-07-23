package com.ventas.blancaley.dto;

import java.util.List;

public class PaymentPreferenceRequestDTO {

    private Long orderId;
    private List<PaymentItemDTO> items;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public List<PaymentItemDTO> getItems() {
        return items;
    }

    public void setItems(List<PaymentItemDTO> items) {
        this.items = items;
    }
}
