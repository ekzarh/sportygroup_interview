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
curl --header "Content-Type: application/json" --request GET http://localhost:8080/bets/20101000
```

## Assumptions and Questions
1. How many jackpots and bets-per-jackpot are expected to be handled by service in hypothetical business case ? Assumed:
   dozens-hundreds of jackpots and hundreds-thousands of bets per jackpot
2. Bet Id is managed externally and known by api consumer before call. Assumed: yes because it is needed for winning
   endpoint and managing it in service would imply tradeoff between solution quality and scope increase with things not
   explicitly required.
3. Biggest question:
   Does hypothetical business case require capability to evaluate winning bets after extended amount of time passed
   after their placement?
   Underlying technical question is: does service need to evaluate each bet in question specifically at the moment when
   2nd endpoint is being called?
   And the reason behind this question is that with 2 endpoints as described, the chance of each bet winning according
   to specified configuration would be heavily influenced by API client and whether it calls each participating bet and
   in correct order.

My assumption is that( unless there is some specific developer skill to be verified by implementing bet winning the way
it's described) it would be better to evaluate that bet wins jackpot the moment when corresponding event is consumed by
Kafka consumer. This way solution would better achieve quality attributes of real-life software: loose coupling, high
cohesion, reliability, fault-tolerance etc.

## Decisions
- Using Kafka partitions and topic key to ensure bets for the same jackpot are processed one by one thus preventing
  concurrency issue by design. Transaction here is used for all-or-none update of contribution, winning bet and jackpot
  pool, thus could be replaced by programmatic duplicates handling to improve performance.
- Designed Reward and Contribution design:
  - allows each jackpot to have custom set of parameter values and selected chance formula configurable  in runtime
  - allows reusing sets of parameters by future chance formulas. 
  - New chance formula creation requires code change but is simple: 
    - class with logic implementing one of strategy interfaces
    - strategy type enum value - identifier ofr new formula
    - entry in one of strategies Maps that links that links strategy to set of parameters
  - New set of parameters can be easily added by 
    - creating new entity that extends one of *Parameters abstract classes
    - db table for this new entity
Strategy instance maps and parameter implementation casting are the only two potential points of runtime failures.
- Using HTTP 200 and win boolean flag for reward endpoint instead of 404 when bet did not win. Calling for non-winning
  bet is a very much
  likely usage scenario. It is better for observability (error metric) and performance (raising an exception). Also,
  technically, some initial pool, contribution and win percentage combinations it is possible to have a case of winning
  bet with zero reward amount, proper handling of which is beyond 90 min estimate.
- Used hardcoded ids instead of sequences to save time on adding and testing them together with flyway migration

## Leftovers
- database shared between microservice, although in this particular case - readonly access to immutable row - in real scenario it could be kept as tradeoff in favor of better performance 
- denormalization of schema. Winning bet could be reduced to just id whose presence it table indicates winning bet
- testing transactions work as expected
- check constraints for percentage columns
- align scales and precisions in tables
- nonexistent jackpot test
- tests with mocked random service instead of if
- unit test with too big and too small variable win pct

### Error handling 
The following approach was planned but not implemented due to insufficient time.
- Retry infinitely
  - Restoring DB connection - using Spring Retry
  - Kafka Consumer out of the box
  - JackpotBetsProcessor - if unexpected errors - manual offset commit
- Finite retries
  - Bet Producer - delegate further handling to the client through api error response when limit reached  
- Log error and move on
  - Missing Jackpot
  - Duplicate existing Contribution or Reward entry 
  - in real solution each error would also metric and alert discriminate between occasional invalid input and potential bigger issue



## Notes
