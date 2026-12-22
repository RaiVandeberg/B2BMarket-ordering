package com.B2BMarket.ordering.presentation.customer;


import com.B2BMarket.ordering.application.commons.AddressData;
import com.B2BMarket.ordering.application.customer.management.CustomerInput;
import com.B2BMarket.ordering.application.customer.management.CustomerManagementApplicationService;
import com.B2BMarket.ordering.application.customer.management.CustomerUpdateInput;
import com.B2BMarket.ordering.application.customer.query.*;
import com.B2BMarket.ordering.application.shoppingcart.query.ShoppingCartQueryService;
import com.B2BMarket.ordering.domain.model.DomainException;
import com.B2BMarket.ordering.domain.model.customer.CustomerArchivedException;
import com.B2BMarket.ordering.domain.model.customer.CustomerEmailIsInUseException;
import com.B2BMarket.ordering.domain.model.customer.CustomerId;
import com.B2BMarket.ordering.domain.model.customer.CustomerNotFoundException;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.hamcrest.Matchers;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@WebMvcTest(controllers = CustomerController.class)
class CustomerControllerContractTest {


    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private CustomerManagementApplicationService customerManagementApplicationService;

    @MockitoBean
    private CustomerQueryService customerQueryService;

    @MockitoBean
    private ShoppingCartQueryService shoppingCartQueryService;

    @BeforeEach
    public void setUpAll() {
        RestAssuredMockMvc.mockMvc(MockMvcBuilders.webAppContextSetup(context)
                .defaultResponseCharacterEncoding(StandardCharsets.UTF_8)
                .build());
        RestAssuredMockMvc.enableLoggingOfRequestAndResponseIfValidationFails();

    }

    @Test
    public void createCustomerContract(){
        CustomerOutput customerOutput = CustomerOutputTestDataBuilder.existing().build();
        UUID customerId = UUID.randomUUID();

        Mockito.when(customerManagementApplicationService.create(Mockito.any(CustomerInput.class)))
                .thenReturn(customerId);
        Mockito.when(customerQueryService.findById(Mockito.any(UUID.class)))
                .thenReturn(customerOutput);

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "email": "johndoe@email.com",
                  "document": "12345",
                  "phone": "1191234564",
                  "birthDate": "1991-07-05",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .post("api/v1/customers")
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .statusCode(HttpStatus.CREATED.value())
                    .header("Location", Matchers.containsString("api/v1/customers/" + customerId))
                    .body(
                        "id", Matchers.notNullValue(),
                        "firstName", Matchers.is("John"),
                        "lastName", Matchers.is("Doe"),
                        "email", Matchers.is("johndoe@email.com"),
                        "document", Matchers.is("12345"),
                        "phone", Matchers.is("1191234564"),
                        "birthDate", Matchers.is("1991-07-05"),
                        "loyaltyPoints", Matchers.is(0),
                        "registeredAt", Matchers.notNullValue(),
                        "archivedAt", Matchers.nullValue(),
                        "promotionNotificationsAllowed", Matchers.is(false),
                        "archived", Matchers.is(false),
                        "address.street", Matchers.is("Bourbon Street"),
                        "address.number", Matchers.is("2000"),
                        "address.complement", Matchers.is("apt 122"),
                        "address.neighborhood", Matchers.is("North Ville"),
                        "address.city", Matchers.is("Yostfort"),
                        "address.state", Matchers.is("South Carolina"),
                        "address.zipCode", Matchers.is("12321")
                    );
    }

    @Test
    public void createCustomerError400Contract(){

        String jsonInput = """
                {
                  "firstName": "",
                  "lastName": "",
                  "email": "johndoe@email.com",
                  "document": "12345",
                  "phone": "1191234564",
                  "birthDate": "1991-07-05",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

            RestAssuredMockMvc.given()
                        .accept(MediaType.APPLICATION_JSON_VALUE)
                        .body(jsonInput)
                        .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .when()
                        .post("api/v1/customers")
                    .then()
                        .assertThat()
                        .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                        .statusCode(HttpStatus.BAD_REQUEST.value())
                    .body(
                            "status", Matchers.is(HttpStatus.BAD_REQUEST.value()),
                            "type", Matchers.is("/errors/invalid-fields"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue(),
                            "fields", Matchers.notNullValue()

                    );
    }

    @Test
    public void createCustomerError409Contract(){
        Mockito.when(customerManagementApplicationService.create(Mockito.any(CustomerInput.class)))
                .thenThrow(new CustomerEmailIsInUseException());

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "email": "johndoe@email.com",
                  "document": "12345",
                  "phone": "1191234564",
                  "birthDate": "1991-07-05",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc.given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .post("api/v1/customers")
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.CONFLICT.value())
                .body(
                        "status", Matchers.is(HttpStatus.CONFLICT.value()),
                        "type", Matchers.is("/errors/conflict"),
                        "title", Matchers.notNullValue(),
                        "detail", Matchers.notNullValue(),
                        "instance", Matchers.notNullValue()
                );
    }

    @Test
    public void createCustomerError422Contract(){
        Mockito.when(customerManagementApplicationService.create(Mockito.any(CustomerInput.class)))
                .thenThrow(new DomainException("Customer cannot be registered"));

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "email": "johndoe@email.com",
                  "document": "12345",
                  "phone": "1191234564",
                  "birthDate": "1991-07-05",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc.given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .post("api/v1/customers")
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.UNPROCESSABLE_ENTITY.value())
                .body(
                        "status", Matchers.is(HttpStatus.UNPROCESSABLE_ENTITY.value()),
                        "type", Matchers.is("/errors/unprocessable-entity"),
                        "title", Matchers.notNullValue(),
                        "detail", Matchers.notNullValue(),
                        "instance", Matchers.notNullValue()
                );
    }

    @Test
    public void createCustomerError500Contract(){
        Mockito.when(customerManagementApplicationService.create(Mockito.any(CustomerInput.class)))
                .thenThrow(new RuntimeException("Unexpected error"));

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "email": "johndoe@email.com",
                  "document": "12345",
                  "phone": "1191234564",
                  "birthDate": "1991-07-05",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc.given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .post("api/v1/customers")
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .body(
                        "status", Matchers.is(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                        "type", Matchers.is("/errors/internal"),
                        "title", Matchers.notNullValue(),
                        "detail", Matchers.notNullValue(),
                        "instance", Matchers.notNullValue()
                );
    }

    @Test
    public void findCustomerContract(){
        int sizeLimit = 5;
        int pageNumber = 0;

        CustomerSummaryOutput customer1 = CustomerSummaryOutputTestDataBuilder.existing().build();
        CustomerSummaryOutput customer2 = CustomerSummaryOutputTestDataBuilder.existingAlt1().build();

        Mockito.when(customerQueryService.filter(Mockito.any(CustomerFilter.class)))
                .thenReturn(new PageImpl<>(List.of(customer1, customer2)));

        DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .queryParam("size", sizeLimit)
                    .queryParam("page", pageNumber)
                .when()
                    .get("api/v1/customers")
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .statusCode(HttpStatus.OK.value())
                    .body(
                            "number", Matchers.equalTo(pageNumber),
                            "size", Matchers.equalTo(2),
                            "totalPages", Matchers.equalTo(1),
                            "totalElements", Matchers.equalTo(2),

                            "content[0].id", Matchers.equalTo(customer1.getId().toString()),
                            "content[0].firstName", Matchers.equalTo(customer1.getFirstName()),
                            "content[0].lastName", Matchers.is(customer1.getLastName()),
                            "content[0].email", Matchers.is(customer1.getEmail()),
                            "content[0].document", Matchers.is(customer1.getDocument()),
                            "content[0].phone", Matchers.is(customer1.getPhone()),
                            "content[0].birthDate", Matchers.is(customer1.getBirthDate().toString()),
                            "content[0].loyaltyPoints", Matchers.is(customer1.getLoyaltyPoints()),
                            "content[0].registeredAt", Matchers.is(customer1.getRegisteredAt().format(dateTimeFormatter)),
                            "content[0].promotionNotificationsAllowed", Matchers.is(customer1.getPromotionNotificationsAllowed()),
                            "content[0].archived", Matchers.is(customer1.getArchived()),

                            "content[1].id", Matchers.equalTo(customer2.getId().toString()),
                            "content[1].firstName", Matchers.equalTo(customer2.getFirstName()),
                            "content[1].lastName", Matchers.is(customer2.getLastName()),
                            "content[1].email", Matchers.is(customer2.getEmail()),
                            "content[1].document", Matchers.is(customer2.getDocument()),
                            "content[1].phone", Matchers.is(customer2.getPhone()),
                            "content[1].birthDate", Matchers.is(customer2.getBirthDate().toString()),
                            "content[1].loyaltyPoints", Matchers.is(customer2.getLoyaltyPoints()),
                            "content[1].registeredAt", Matchers.is(customer2.getRegisteredAt().format(dateTimeFormatter)),
                            "content[1].promotionNotificationsAllowed", Matchers.is(customer2.getPromotionNotificationsAllowed()),
                            "content[1].archived", Matchers.is(customer2.getArchived())
                    );
    }

    @Test
    public void findByIdContract(){
        CustomerOutput customer = CustomerOutputTestDataBuilder.existing().build();

        Mockito.when(customerQueryService.findById(customer.getId()))
                .thenReturn(customer);

        AddressData address = customer.getAddress();

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .get("api/v1/customers/{customerId}", customer.getId())
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .statusCode(HttpStatus.OK.value())
                    .body("id", Matchers.equalTo(customer.getId().toString()),
                            "firstName", Matchers.equalTo(customer.getFirstName()),
                            "lastName", Matchers.is(customer.getLastName()),
                            "email", Matchers.is(customer.getEmail()),
                            "document", Matchers.is(customer.getDocument()),
                            "phone", Matchers.is(customer.getPhone()),
                            "birthDate", Matchers.is(customer.getBirthDate().toString()),
                            "loyaltyPoints", Matchers.is(customer.getLoyaltyPoints()),
                            "registeredAt", Matchers.is(customer.getRegisteredAt().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                            "archivedAt", Matchers.nullValue(),
                            "promotionNotificationsAllowed", Matchers.is(customer.getPromotionNotificationsAllowed()),
                            "archived", Matchers.is(customer.getArchived()),
                            "address.street", Matchers.is(address.getStreet()),
                            "address.number", Matchers.is(address.getNumber()),
                            "address.complement", Matchers.is(address.getComplement()),
                            "address.neighborhood", Matchers.is(address.getNeighborhood()),
                            "address.city", Matchers.is(address.getCity()),
                            "address.state", Matchers.is(address.getState()),
                            "address.zipCode", Matchers.is(address.getZipCode())
                    );
    }

    @Test
    public void findByIdError404Contract(){
        UUID customerId = UUID.randomUUID();

        Mockito.when(customerQueryService.findById(customerId))
                .thenThrow(new CustomerNotFoundException(new CustomerId(customerId)));

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .get("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.NOT_FOUND.value())
                    .body(
                            "status", Matchers.is(HttpStatus.NOT_FOUND.value()),
                            "type", Matchers.is("/errors/not-found"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue()
                    );
    }

    @Test
    public void updateCustomerContract(){
        CustomerOutput customer = CustomerOutputTestDataBuilder.existing().build();

        Mockito.when(customerQueryService.findById(customer.getId()))
                .thenReturn(customer);

        AddressData address = customer.getAddress();

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "phone": "1191234564",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .put("api/v1/customers/{customerId}", customer.getId())
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                    .statusCode(HttpStatus.OK.value())
                    .body("id", Matchers.equalTo(customer.getId().toString()),
                            "firstName", Matchers.equalTo(customer.getFirstName()),
                            "lastName", Matchers.is(customer.getLastName()),
                            "email", Matchers.is(customer.getEmail()),
                            "document", Matchers.is(customer.getDocument()),
                            "phone", Matchers.is(customer.getPhone()),
                            "birthDate", Matchers.is(customer.getBirthDate().toString()),
                            "loyaltyPoints", Matchers.is(customer.getLoyaltyPoints()),
                            "registeredAt", Matchers.is(customer.getRegisteredAt().format(DateTimeFormatter.ISO_OFFSET_DATE_TIME)),
                            "archivedAt", Matchers.nullValue(),
                            "promotionNotificationsAllowed", Matchers.is(customer.getPromotionNotificationsAllowed()),
                            "archived", Matchers.is(customer.getArchived()),
                            "address.street", Matchers.is(address.getStreet()),
                            "address.number", Matchers.is(address.getNumber()),
                            "address.complement", Matchers.is(address.getComplement()),
                            "address.neighborhood", Matchers.is(address.getNeighborhood()),
                            "address.city", Matchers.is(address.getCity()),
                            "address.state", Matchers.is(address.getState()),
                            "address.zipCode", Matchers.is(address.getZipCode())
                    );

        Mockito.verify(customerManagementApplicationService)
                .update(Mockito.eq(customer.getId()), Mockito.any(CustomerUpdateInput.class));
    }

    @Test
    public void updateCustomerError400Contract(){
        UUID customerId = UUID.randomUUID();

        String jsonInput = """
                {
                  "firstName": "",
                  "lastName": "Doe",
                  "phone": "1191234564",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .put("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.BAD_REQUEST.value())
                    .body(
                            "status", Matchers.is(HttpStatus.BAD_REQUEST.value()),
                            "type", Matchers.is("/errors/invalid-fields"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue(),
                            "fields.firstName", Matchers.notNullValue(),
                            "fields.'address.street'", Matchers.notNullValue()
                    );
    }

    @Test
    public void updateCustomerError404Contract(){
        UUID customerId = UUID.randomUUID();

        Mockito.doThrow(new CustomerNotFoundException(new CustomerId(customerId)))
                .when(customerManagementApplicationService)
                .update(Mockito.eq(customerId), Mockito.any(CustomerUpdateInput.class));

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "phone": "1191234564",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .put("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.NOT_FOUND.value())
                    .body(
                            "status", Matchers.is(HttpStatus.NOT_FOUND.value()),
                            "type", Matchers.is("/errors/not-found"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue()
                    );
    }

    @Test
    public void updateCustomerError409Contract(){
        UUID customerId = UUID.randomUUID();

        Mockito.doThrow(new CustomerEmailIsInUseException())
                .when(customerManagementApplicationService)
                .update(Mockito.eq(customerId), Mockito.any(CustomerUpdateInput.class));

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "phone": "1191234564",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .put("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.CONFLICT.value())
                    .body(
                            "status", Matchers.is(HttpStatus.CONFLICT.value()),
                            "type", Matchers.is("/errors/conflict"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue()
                    );
    }

    @Test
    public void updateCustomerError422Contract(){
        UUID customerId = UUID.randomUUID();

        Mockito.doThrow(new CustomerArchivedException())
                .when(customerManagementApplicationService)
                .update(Mockito.eq(customerId), Mockito.any(CustomerUpdateInput.class));

        String jsonInput = """
                {
                  "firstName": "John",
                  "lastName": "Doe",
                  "phone": "1191234564",
                  "promotionNotificationsAllowed": false,
                  "address": {
                    "street": "Bourbon Street",
                    "number": "2000",
                    "complement": "apt 122",
                    "neighborhood": "North Ville",
                    "city": "Yostfort",
                    "state": "South Carolina",
                    "zipCode": "12321"
                  }
                }
                """;

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .body(jsonInput)
                    .contentType(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .put("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.UNPROCESSABLE_ENTITY.value())
                    .body(
                            "status", Matchers.is(HttpStatus.UNPROCESSABLE_ENTITY.value()),
                            "type", Matchers.is("/errors/unprocessable-entity"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue()
                    );
    }

    @Test
    public void deleteCustomerContract(){
        UUID customerId = UUID.randomUUID();

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .delete("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .statusCode(HttpStatus.NO_CONTENT.value());

        Mockito.verify(customerManagementApplicationService).archive(customerId);
    }

    @Test
    public void deleteCustomerError404Contract(){
        UUID customerId = UUID.randomUUID();

        Mockito.doThrow(new CustomerNotFoundException(new CustomerId(customerId)))
                .when(customerManagementApplicationService)
                .archive(customerId);

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .delete("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.NOT_FOUND.value())
                    .body(
                            "status", Matchers.is(HttpStatus.NOT_FOUND.value()),
                            "type", Matchers.is("/errors/not-found"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue()
                    );
    }

    @Test
    public void deleteCustomerError422Contract(){
        UUID customerId = UUID.randomUUID();

        Mockito.doThrow(new CustomerArchivedException())
                .when(customerManagementApplicationService)
                .archive(customerId);

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .delete("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.UNPROCESSABLE_ENTITY.value())
                    .body(
                            "status", Matchers.is(HttpStatus.UNPROCESSABLE_ENTITY.value()),
                            "type", Matchers.is("/errors/unprocessable-entity"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue()
                    );
    }

    @Test
    public void deleteCustomerError500Contract(){
        UUID customerId = UUID.randomUUID();

        Mockito.doThrow(new RuntimeException("Unexpected error"))
                .when(customerManagementApplicationService)
                .archive(customerId);

        RestAssuredMockMvc
                .given()
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                .when()
                    .delete("api/v1/customers/{customerId}", customerId)
                .then()
                    .assertThat()
                    .contentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE)
                    .statusCode(HttpStatus.INTERNAL_SERVER_ERROR.value())
                    .body(
                            "status", Matchers.is(HttpStatus.INTERNAL_SERVER_ERROR.value()),
                            "type", Matchers.is("/errors/internal"),
                            "title", Matchers.notNullValue(),
                            "detail", Matchers.notNullValue(),
                            "instance", Matchers.notNullValue()
                    );
    }
}