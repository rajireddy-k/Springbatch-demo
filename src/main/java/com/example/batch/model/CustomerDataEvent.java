package com.example.batch.model;

import lombok.Data;

@Data
public class CustomerDataEvent {

    private String eventType;
    private Customer customer;

}
