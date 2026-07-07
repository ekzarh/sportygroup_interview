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
curl --header "Content-Type: application/json" --request POST --data @sample_body.json http://localhost:8080/sample
```