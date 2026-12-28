package com.B2BMarket.ordering.presentation.shoppingcart;

import com.B2BMarket.ordering.application.shoppingcart.query.ShoppingCartItemOutput;
import com.B2BMarket.ordering.application.shoppingcart.query.ShoppingCartOutput;
import com.B2BMarket.ordering.application.shoppingcart.query.ShoppingCartQueryService;
import com.B2BMarket.ordering.infrastructure.persistence.customer.CustomerPersistenceEntityRepository;
import com.B2BMarket.ordering.infrastructure.persistence.shoppingcart.ShoppingCartPersistenceEntityRepository;
import com.B2BMarket.ordering.infrastructure.persistence.shoppingcart.ShoppingCartPersistenceEntityTestDataBuilder;
import com.B2BMarket.ordering.utils.B2BMarketResourceUtils;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.extension.responsetemplating.ResponseTemplateTransformer;
import io.restassured.RestAssured;
import io.restassured.path.json.config.JsonPathConfig;
import org.assertj.core.api.Assertions;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.jdbc.Sql;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.UUID;

import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static io.restassured.config.JsonConfig.jsonConfig;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Sql(scripts = "classpath:db/testdata/afterMigrate.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@Sql(scripts = "classpath:db/clean/afterMigrate.sql", executionPhase = Sql.ExecutionPhase.AFTER_TEST_CLASS)
public class ShoppingCartControllerIT {

    @LocalServerPort
    private int port;

    @Autowired
    private CustomerPersistenceEntityRepository customerRepository;

    @Autowired
    private ShoppingCartPersistenceEntityRepository shoppingCartRepository;

    @Autowired
    private ShoppingCartQueryService shoppingCartQueryService;

    private static final UUID customerWithEmptyShoppingCartId = UUID.fromString("5f6b7d8e-9c0a-1b2d-3c4a-5f6b7d8e9c0a");

    private static final UUID customerWithoutShoppingCartId = UUID.fromString("3a4b5c6d-7e8f-9a0b-1c2d-3e4f5a6b7c8d");

    private static final UUID validShoppingCartId = UUID.fromString("277297bf-e586-4389-9f21-b3ce0c3f6580");

    private static final UUID validProductId = UUID.fromString("fffe6ec2-7103-48b3-8e4f-3b58e43fb75a");

    private WireMockServer wireMockProductCatalog;
    private WireMockServer wireMockRapidex;

    @BeforeEach
    public void setup() {
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.port = port;

        RestAssured.config().jsonConfig(jsonConfig().numberReturnType(JsonPathConfig.NumberReturnType.BIG_DECIMAL));

        wireMockRapidex = new WireMockServer(options()
                    .port(8782)
                    .usingFilesUnderDirectory("src/test/resources/wiremock/rapidex")
                    .extensions(new ResponseTemplateTransformer(true)));

        wireMockProductCatalog = new WireMockServer(options()
                    .port(8781)
                    .usingFilesUnderDirectory("src/test/resources/wiremock/product-catalog")
                    .extensions(new ResponseTemplateTransformer(true)));

        wireMockRapidex.start();

        wireMockProductCatalog.start();
    }

    @AfterEach
    public void after() {
        wireMockRapidex.stop();
        wireMockProductCatalog.stop();
    }

    @Test
    public void shouldCreateShoppingCart() {
        String json = B2BMarketResourceUtils.readContent("json/create-shopping-cart.json");

        String createdShoppingCartId = RestAssured
            .given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(json)
            .when()
                .post("/api/v1/shopping-carts")
            .then()
                .assertThat()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .statusCode(HttpStatus.CREATED.value())
                .body("id", Matchers.not(Matchers.emptyString()),
                        "customerId", Matchers.is(customerWithoutShoppingCartId.toString()))
            .extract()
                .jsonPath().getString("id");

        boolean shoppingCartExists = shoppingCartRepository.existsById(UUID.fromString(createdShoppingCartId));
        Assertions.assertThat(shoppingCartExists).isTrue();
    }

    @Test
    public void shouldNotCreateShoppingCartWhenRequiredFieldsAreInvalid() {
        String json = B2BMarketResourceUtils.readContent("json/create-shopping-cart-with-invalid-data.json");

        RestAssured
            .given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(json)
            .when()
                .post("/api/v1/shopping-carts")
            .then()
                .assertThat()
                .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                .statusCode(HttpStatus.BAD_REQUEST.value());
    }

    @Test
    public void shouldAddItemToShoppingCart() {
        shoppingCartRepository.saveAndFlush(
                ShoppingCartPersistenceEntityTestDataBuilder.existingShoppingCart()
                        .id(validShoppingCartId)
                        .customer(customerRepository.getReferenceById(customerWithEmptyShoppingCartId))
                        .totalAmount(BigDecimal.ZERO)
                        .totalItems(0)
                        .items(new HashSet<>())
                        .build()
        );

        String json = B2BMarketResourceUtils.readContent("json/add-shopping-cart-item.json");

        RestAssured
            .given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(json)
            .when()
                .post("/api/v1/shopping-carts/{shoppingCartId}/items", validShoppingCartId)
            .then()
                .assertThat()
                .statusCode(HttpStatus.NO_CONTENT.value());

        ShoppingCartOutput shoppingCart = shoppingCartQueryService.findById(validShoppingCartId);
        Assertions.assertThat(shoppingCart.getTotalItems()).isEqualTo(2);
        Assertions.assertThat(shoppingCart.getItems()).hasSize(1);

        ShoppingCartItemOutput item = shoppingCart.getItems().get(0);
        Assertions.assertThat(item.getProductId()).isEqualTo(validProductId);
        Assertions.assertThat(item.getName()).isEqualTo("Notebook X11");
        Assertions.assertThat(item.getPrice()).isEqualByComparingTo(new BigDecimal("1000.00"));
        Assertions.assertThat(item.getQuantity()).isEqualTo(2);
    }

    @Test
    public void shouldNotAddItemWhenShoppingCartWasNotFound() {
        String json = B2BMarketResourceUtils.readContent("json/add-shopping-cart-item.json");
        UUID notFoundShoppingCartId = UUID.randomUUID();

        RestAssured
            .given()
                .accept(MediaType.APPLICATION_JSON_VALUE)
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(json)
            .when()
                .post("/api/v1/shopping-carts/{shoppingCartId}/items", notFoundShoppingCartId)
            .then()
                .assertThat()
                .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                .statusCode(HttpStatus.NOT_FOUND.value());
    }

}
