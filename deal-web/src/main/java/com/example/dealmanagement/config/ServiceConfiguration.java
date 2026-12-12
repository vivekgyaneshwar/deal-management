package com.example.dealmanagement.config;

import com.example.dealmanagement.service.CustomerService;
import com.example.dealmanagement.service.CustomerStore;
import com.example.dealmanagement.service.DealService;
import com.example.dealmanagement.service.DealStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ServiceConfiguration {
    @Bean
    CustomerService customerService(CustomerStore customers) {
        return new CustomerService(customers);
    }

    @Bean
    DealService dealService(DealStore deals, CustomerStore customers) {
        return new DealService(deals, customers);
    }
}
