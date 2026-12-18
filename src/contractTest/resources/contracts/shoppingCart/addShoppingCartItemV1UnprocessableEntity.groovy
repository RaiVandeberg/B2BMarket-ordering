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
                productId: "9c1d4e2b-3f5a-4c6d-8e7f-0a1b2c3d4e5f",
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
