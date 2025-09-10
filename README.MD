#### How to Run

**Unzip:**

unzip compression-benchmark.zip
```
cd compression-benchmark
```
**Build:**
```
mvn clean install
```

**Run Spring Boot Server:**
```
mvn spring-boot:run
```
**In another terminal, run the client:**
```
mvn exec:java -Dexec.mainClass=com.example.compress.client.BenchmarkClient
```

➝ You’ll see JSON results with compression ratio, compressed size, and timings.
Run JMH Benchmarks
```
mvn test-compile
java -jar target/benchmarks.jar
```
➝ Console output will show throughput and timings for each algorithm.