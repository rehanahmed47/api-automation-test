# API Automation Test

Cucumber + RestAssured test framework for API testing.

## Requirements
- Java 11+
- Maven

## Run Tests

```
mvn clean test
```

Run specific test:
```
mvn test -Dcucumber.filter.tags="@case1"
mvn test -Dcucumber.filter.tags="@case2"
mvn test -Dcucumber.filter.tags="@case3"
```

## Reports
After running, check `target/cucumber-reports/cucumber-report.html`
