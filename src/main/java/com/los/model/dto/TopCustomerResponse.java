package com.los.model.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TopCustomerResponse {
    private String customerName;
    private long approvedCount;
}
