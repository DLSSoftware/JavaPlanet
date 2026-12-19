import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "should create an order and return 201 with status CREATED"
    request {
        method POST()
        url "/api/orders"
        headers {
            contentType applicationJson()
        }
        body(
                customerName: "Ravi",
                product: "Laptop",
                quantity: 1,
                price: 500.0
        )
    }
    response {
        status CREATED()
        headers {
            contentType applicationJson()
        }
        body(
                id: 1,
                customerName: "Ravi",
                product: "Laptop",
                quantity: 1,
                price: 500.0,
                status: "CREATED"
        )
    }
}
