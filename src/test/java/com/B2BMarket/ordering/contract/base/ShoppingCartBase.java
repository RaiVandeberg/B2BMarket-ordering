package com.B2BMarket.ordering.contract.base;

import com.B2BMarket.ordering.application.shoppingcart.management.ShoppingCartManagementApplicationService;
import com.B2BMarket.ordering.application.shoppingcart.query.ShoppingCartOutputTestDataBuilder;
import com.B2BMarket.ordering.application.shoppingcart.query.ShoppingCartQueryService;
import com.B2BMarket.ordering.domain.model.customer.CustomerAlreadyHaveShoppingCartException;
import com.B2BMarket.ordering.domain.model.customer.CustomerId;
import com.B2BMarket.ordering.domain.model.product.ProductId;
import com.B2BMarket.ordering.domain.model.product.ProductOutOfStockException;
import com.B2BMarket.ordering.domain.model.shoppingcart.ShoppingCartId;
import com.B2BMarket.ordering.domain.model.shoppingcart.ShoppingCartNotFoundException;
import com.B2BMarket.ordering.presentation.shoppingcart.ShoppingCartController;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.util.UUID;

@WebMvcTest(controllers = ShoppingCartController.class)
public class ShoppingCartBase {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private ShoppingCartManagementApplicationService managementService;

    @MockitoBean
    private ShoppingCartQueryService queryService;

    public static final UUID validShoppingCartId = UUID.fromString("ad265aa3-c77d-46e9-9782-b70c487c1e17");

    public static final UUID notFoundShoppingCartId = UUID.fromString("e2103964-5353-4910-81ee-212a40a2ca70");

    public static final UUID customerWithShoppingCartId = UUID.fromString("0a0b6f1e-5c3d-4b2a-9e8f-7d6c5b4a3f21");

    public static final UUID outOfStockProductId = UUID.fromString("9c1d4e2b-3f5a-4c6d-8e7f-0a1b2c3d4e5f");

    @BeforeEach
    void setUp() {
        RestAssuredMockMvc.mockMvc(
                MockMvcBuilders.webAppContextSetup(context)
                        .defaultResponseCharacterEncoding(StandardCharsets.UTF_8)
                        .build()
        );

        RestAssuredMockMvc.enableLoggingOfRequestAndResponseIfValidationFails();

        Mockito.when(queryService.findById(validShoppingCartId))
                .thenReturn(ShoppingCartOutputTestDataBuilder.aShoppingCart().id(validShoppingCartId).build());

        Mockito.when(queryService.findById(notFoundShoppingCartId))
                .thenThrow(new ShoppingCartNotFoundException(new ShoppingCartId(notFoundShoppingCartId)));

        Mockito.when(managementService.createNew(Mockito.any(UUID.class)))
                .thenReturn(validShoppingCartId);

        Mockito.when(managementService.createNew(customerWithShoppingCartId))
                .thenThrow(new CustomerAlreadyHaveShoppingCartException(new CustomerId(customerWithShoppingCartId)));

        Mockito.doThrow(new ProductOutOfStockException(new ProductId(outOfStockProductId)))
                .when(managementService)
                .addItem(Mockito.argThat(input -> outOfStockProductId.equals(input.getProductId())));

        Mockito.doThrow(new ShoppingCartNotFoundException(new ShoppingCartId(notFoundShoppingCartId)))
                .when(managementService)
                .removeItem(Mockito.eq(notFoundShoppingCartId), Mockito.any(UUID.class));
    }
}
