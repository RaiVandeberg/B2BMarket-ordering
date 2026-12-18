package contracts.shoppingCart

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    priority 1
    request {
        method POST()
        urlPath("/api/v1/shopping-carts/5f0c2d7e-8a41-4b9c-b3e6-1d2a9f7c4e80/items")
        headers {
            contentType("application/json")
        }
        body([
                productId: value(
                        test("a1b2c3d4-e5f6-7890-abcd-ef1234567890"),
                        stub(anyUuid())
                ),
                quantity: value(
                        test(2),
                        stub(anyPositiveInt())
                )
        ])
    }
    response {
        status 409
        headers {
            contentType "application/problem+json"
        }
        body([
                instance: fromRequest().path(),
                type: "/errors/conflict",
                title: "Conflict"
        ])
    }
}
