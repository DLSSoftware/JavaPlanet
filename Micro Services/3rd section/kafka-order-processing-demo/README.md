# Online Order Processing System
## Event-Driven Microservices Using Apache Kafka

Event flow
  order-service     --(order-created)-->    inventory-service    (reserves stock)
                                       \->  notification-service (order received e-mail)
  inventory-service --(inventory-result)--> order-service        (CONFIRMED / REJECTED)
                                       \->  notification-service (confirmed / rejected e-mail)

| Service              | Port | Database              | Kafka role                                     |
|----------------------|------|-----------------------|------------------------------------------------|
| order-service        | 8081 | kafka_order_db        | produces order-created, consumes inventory-result |
| inventory-service    | 8082 | kafka_inventory_db    | consumes order-created, produces inventory-result |
| notification-service | 8083 | kafka_notification_db | consumes both topics                           |

## Run
1. Start Kafka:  `docker compose up -d`      (Kafka listens on localhost:9092)
2. Set your MySQL username/password in the three application.properties files.
3. `mvn clean install -DskipTests`
4. Start the three services (any order): `mvn spring-boot:run` inside each folder.

## URLs and payloads
Inventory (8082)
- POST http://localhost:8082/api/inventory/items
  `{ "productName": "Laptop", "unitPrice": 55000.00, "availableQuantity": 10 }`
  `{ "productName": "Wireless Mouse", "unitPrice": 799.00, "availableQuantity": 50 }`
- GET  http://localhost:8082/api/inventory/items
- GET  http://localhost:8082/api/inventory/reservations

Order (8081)
- POST http://localhost:8081/api/orders
  `{ "customerName": "Ravi Kumar", "customerEmail": "ravi@example.com", "productId": 2, "quantity": 2 }`
- GET  http://localhost:8081/api/orders
- GET  http://localhost:8081/api/orders/1

Notification (8083)
- GET  http://localhost:8083/api/notifications
- GET  http://localhost:8083/api/notifications/order/1

## Kafka commands (Docker)
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --list
docker exec -it kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic order-created
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic order-created --from-beginning
docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic inventory-result --from-beginning
docker exec -it kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group inventory-group

## Experiments
1. Normal order           -> 202 PENDING, then CONFIRMED after about a second
2. Quantity above stock   -> REJECTED with the reason
3. Stop inventory-service, place orders (they stay PENDING), start it again -> they become CONFIRMED
4. Stop Kafka (docker stop kafka), place an order -> 503, status EVENT_PUBLISH_FAILED
5. Send the same event twice with the console producer -> the duplicate is ignored
