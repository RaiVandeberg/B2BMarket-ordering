package com.B2BMarket.ordering.domain.model.order;


import com.B2BMarket.ordering.domain.model.commons.ZipCode;
import com.B2BMarket.ordering.domain.model.order.shipping.OriginAddressService;
import com.B2BMarket.ordering.domain.model.order.shipping.ShippingCostService;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.extension.responsetemplating.ResponseTemplateTransformer;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static com.B2BMarket.ordering.domain.model.order.shipping.ShippingCostService.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;

@SpringBootTest
class ShippingCostServiceIT {

    @Autowired
    private ShippingCostService shippingCostService;

    @Autowired
    private OriginAddressService originAddressService;

    private WireMockServer wireMockRapidex;

    @BeforeEach
    public void setup() {
        wireMockRapidex = new WireMockServer(options()
                    .port(8780)
                    .usingFilesUnderDirectory("src/test/resources/wiremock/rapidex")
                    .extensions(new ResponseTemplateTransformer(true)));

        wireMockRapidex.start();
    }

    @AfterEach
    public void after() {
        wireMockRapidex.stop();
    }

    @Test
    void shouldCalculate(){
        ZipCode origin = originAddressService.originAddress().zipCode();
        ZipCode destination = new ZipCode("12345");

        var calculate = shippingCostService
                .calculate(new CalculationRequest(origin, destination));

        Assertions.assertThat(calculate.cost()).isNotNull();
        Assertions.assertThat(calculate.expectedDate()).isNotNull();
    }
}
