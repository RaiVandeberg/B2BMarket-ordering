package contracts.shoppingCart

import org.springframework.cloud.contract.spec.Contract

Contract.make {
    priority 1
    request {
        method POST()
        url "/api/v1/shopping-carts"
        headers {
            contentType("application/json")
        }
        body([
                customerId: "0a0b6f1e-5c3d-4b2a-9e8f-7d6c5b4a3f21"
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
