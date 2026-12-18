package contracts.shoppingCart

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    priority 1
    request {
        method POST()
        urlPath("/api/v1/shopping-carts/ad265aa3-c77d-46e9-9782-b70c487c1e17/items")
        headers {
            contentType("application/json")
        }
        body([
                productId: "4e8a2c61-9b3d-4f7a-a1c5-6d0e2b9f8a74",
                quantity: value(
                        test(2),
                        stub(anyPositiveInt())
                )
        ])
    }
    response {
        status 422
        headers {
            contentType "application/problem+json"
        }
        body([
                instance: fromRequest().path(),
                type: "/errors/unprocessable-entity",
                title: "Unprocessable entity"
        ])
    }
}
