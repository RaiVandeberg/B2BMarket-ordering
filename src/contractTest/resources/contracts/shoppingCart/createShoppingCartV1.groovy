package contracts.shoppingCart

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    request {
        method POST()
        url "/api/v1/shopping-carts"
        headers {
            contentType("application/json")
        }
        body([
                customerId: value(
                        test("f5ab7a1e-37da-41e1-892b-a1d38275c2f2"),
                        stub(anyUuid())
                )
        ])
    }
    response {
        status 201
        headers {
            contentType('application/json')
            header("Location", value(
                    stub("http://localhost/api/v1/shopping-carts/ad265aa3-c77d-46e9-9782-b70c487c1e17"),
                    test(regex(".*/api/v1/shopping-carts/[a-f0-9-]{36}"))
            ))
        }
        body([
                id: anyUuid(),
                customerId: anyUuid(),
                totalItems: 3,
                totalAmount: 1250.00,
                items: [
                    [
                            id: anyUuid(),
                            productId: anyUuid(),
                            name: "Notebook",
                            price: 500.00,
                            quantity: 2,
                            totalAmount: 1000.00,
                            available: anyBoolean()
                    ],
                    [
                            id: anyUuid(),
                            productId: anyUuid(),
                            name: "Mouse pad",
                            price: 250.00,
                            quantity: 1,
                            totalAmount: 250.00,
                            available: anyBoolean()
                    ]
                ]
        ])
    }
}