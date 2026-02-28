# store-pricing-engine

Lightweight pricing engine for checkout calculations.

## Structure

```
PricingService.java     — orchestrator: validate → subtotal → discount → tax → loyalty
TaxResolver.java        — region-to-tax-rate map
Models.java             — Cart, CartItem, Customer
PricingServiceTest.java — 3 passing tests, 4 TODOs (coverage ~30%)
```

## Known issues

- STOR-901   tax rates hardcoded, should be config-driven
- STOR-1142  loyalty points double-counted on payment retries
- STOR-1201  California customers taxed at wrong rate (undetected duplicate key)
- STOR-1205  test coverage below 40%

## Build

```bash
mvn test
```
