# Dockerized E-Commerce Application

Spring Boot 3.3.x | Java 17 | MySQL 8 | Docker + Docker Compose

Containers: mysql (host port 3307), product-service (8081), order-service (8082)

## Run everything
    docker compose up --build        # first run builds both images (takes a few minutes)
    docker compose up -d --build     # same, in the background

## Useful commands
    docker compose ps                        # containers and status
    docker compose logs -f order-service     # follow one service's logs
    docker compose stop                      # stop, keep data
    docker compose down                      # remove containers, keep the database volume
    docker compose down -v                   # remove containers AND the database volume

## APIs (Postman)
| Method | URL | Body |
|---|---|---|
| POST | http://localhost:8081/api/products | {"name":"Laptop","price":55000.0,"stock":10} |
| POST | http://localhost:8081/api/products | {"name":"Phone","price":20000.0,"stock":25} |
| GET | http://localhost:8081/api/products | - |
| GET | http://localhost:8081/api/products/1 | - |
| DELETE | http://localhost:8081/api/products/2 | - |
| POST | http://localhost:8082/api/orders | {"productId":1,"quantity":2} |
| GET | http://localhost:8082/api/orders | - |
| GET | http://localhost:8082/api/orders/1 | - |

Negative tests: quantity above stock -> 400, unknown productId -> 404,
`docker compose stop product-service` then place an order -> 503.

## Connect a MySQL client (Workbench) from your machine
Host 127.0.0.1, Port 3307, User root, Password root, schemas productdb and orderdb.
