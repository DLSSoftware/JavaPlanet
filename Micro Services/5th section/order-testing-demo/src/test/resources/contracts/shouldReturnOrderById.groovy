import org.springframework.cloud.contract.spec.Contract

Contract.make {
    description "should return an order when it exists"
    request {
        method GET()
        url "/api/orders/1"
    }
    response {
        status OK()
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
