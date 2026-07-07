# System requirements
- Java 21 or compatible
- Docker
- Sufficient storage and memory for 2 Docker images
- Free ports 9092, 5432

# Start guide
1. Run in terminal
```
docker pull apache/kafka:3.7.0
docker run -p 9092:9092 -d --name broker apache/kafka:3.7.0
docker pull postgres:11.10
docker run -p 5432:5432 --name postgres_local -e POSTGRES_PASSWORD="MySample1$ecretPwd." -e POSTGRES_USER=sampleuser -e POSTGRES_DB=sample_db -d postgres:11.10

gradlew build
java -Dspring.profiles.active=local -jar ./jackpot-processor/build/libs/jackpot-processor-0.0.1-boot.jar
```
2. open another terminal
```
java -Dspring.profiles.active=local -jar ./jackpot-api/build/libs/jackpot-api-0.0.1-boot.jar
```

3. use Postman, cUrl or any other tool to call API
```
curl --header "Content-Type: application/json" --request POST --data @bet_body.json http://localhost:8080/bets
curl --header "Content-Type: application/json" --request GET http://localhost:8080/bets/10101000
```


## Decisions
- Using HTTP 200 and win boolean flag for reward endpoint instead of 404. Calling for non-winning bet is a very much likely usage scenario. It is better for observability (error metric) and performance (raising an exception). Also, technically, some initial pool, contribution and win percentage combinations it is possible to have a case of winning bet with zero reward amount, proper handling of which is beyond 90 min estimate.
- Used hardcoded ids instead of sequences to save time on adding and testing them together with flyway migration

## Leftovers
- check constraints for percentage columns
- align scales and precisions in tables
## Assumptions



## Questions

## Notes
- hit 4 hour mark with this commit