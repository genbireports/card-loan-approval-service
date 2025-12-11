# Credit Card Underwriting (Java)

Implements a simplified, policy-driven credit card loan approval workflow:
- Automatic Approval / Decline / Manual Review
- Adverse Action Notice generation for declines
- Credit limit assignment with MCPL enforcement per card tier

## Build & Run
- Java 17+
- Maven 3.9+

```bash
mvn clean package
java -jar target/credit-card-underwriting-1.0.0.jar config/risk-config.yaml config/card-tiers.yaml src/main/resources/examples/sample-applicant.json
