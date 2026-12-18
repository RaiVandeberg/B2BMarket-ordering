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
                customerId: "7d3e9b42-1c6a-4f8e-b5d0-2a9c8e7f6b13"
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
