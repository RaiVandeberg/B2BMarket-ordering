package com.B2BMarket.ordering.presentation;

import com.B2BMarket.ordering.application.commons.AddressData;
import com.B2BMarket.ordering.application.customer.management.CustomerInput;
import com.B2BMarket.ordering.application.customer.management.CustomerManagementApplicationService;
import com.B2BMarket.ordering.application.customer.query.CustomerOutput;
import com.B2BMarket.ordering.application.customer.query.CustomerQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerManagementApplicationService customerManagementApplicationService;
    private final CustomerQueryService customerQueryService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerOutput create(@RequestBody @Valid CustomerInput input){
        UUID customerId = customerManagementApplicationService.create(input);
        return customerQueryService.findById(customerId);
    }
}
