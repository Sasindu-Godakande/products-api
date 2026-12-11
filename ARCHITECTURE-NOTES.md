# Architecture notes (Tutorial 9)

## Layer audit

Checked by reading the code, across every controller and service (`ProductController`, `CustomerController`, `HelloController`, `ProductService`, `CustomerService`).

- **A — Pass.** No controller has a repository field or calls a repository.
- **B — Pass.** No service imports `ResponseEntity`, `HttpStatus` or anything from `org.springframework.http`.
- **C — Fixed.** `CustomerController.getById` built the sample `Customer` and `Address` itself. That moved to the new `CustomerService.getCustomerById`, so every controller method is now one line that calls one service method.
- **D — Fixed.** `ProductService` throws `ProductNotFoundException`, `InvalidProductException` and `DuplicateProductException`; only `GlobalExceptionHandler` (`@RestControllerAdvice`) turns them into 404, 400 and 409. `@ResponseStatus(HttpStatus.NOT_FOUND)` was removed from `ProductNotFoundException`, so no error status is set anywhere except the handler.
- **E — Pass.** `ProductService` depends on the `ProductRepository` interface (field and constructor parameter), not on `InMemoryRepository`.
- **F — Pass.** Constructor injection everywhere. There is no `new ProductService`, no `new InMemoryRepository` and no field `@Autowired` in `src/main/java`.
- **G — Pass.** Every field of a `@Service`, `@RestController` and the exception handler is a `final` collaborator. The only changing state is `InMemoryRepository`'s `store` map and `nextId`, which are the data.

Other fix found during the audit:

- `InMemoryRepository`'s constructor used `store.put(nextId++, new DigitalProduct(nextId, ...))`. Java evaluates `nextId++` first, so the product with id 2 was stored under key 1 (`GET /products/1` answered `"id": 2`). The seed products now go through `save()`, and `InMemoryRepositoryTest.shouldStoreEverySeedProductUnderItsOwnId` guards against it coming back.

## Error responses

Every error has the same JSON shape: `{ "message": "...", "status": 404, "timestamp": "..." }` (`ErrorResponse`).

| Situation | Exception (thrown in) | Status |
|---|---|---|
| No product with that id (GET, DELETE, PATCH discount) | `ProductNotFoundException` (`ProductService`) | 404 |
| Blank name, blank search term, discount rate out of range, discounting a bundle | `InvalidProductException` (`ProductService`) | 400 |
| Negative price in the JSON, broken JSON, unknown product type | `HttpMessageNotReadableException` (Spring/Jackson) | 400 |
| `/products/abc`, `?rate=abc` | `MethodArgumentTypeMismatchException` (Spring) | 400 |
| `/products/search` with no `name` | `MissingServletRequestParameterException` (Spring) | 400 |
| POST with an id that already exists | `DuplicateProductException` (`ProductService`) | 409 |

## Diagrams

Source files are in `docs/diagrams` (PlantUML). Export each to PNG next to its source:

- `class-diagram.puml`: T11 class diagram, all layers
- `post-sequence.puml`: sequence diagram for `POST /products`
- `get-by-id-not-found-sequence.puml`: stretch task 25, the 404 unhappy path
- `use-case.puml`: stretch task 27, use case diagram

## Architecture rationale

<!-- Write about 50 words under each heading, in your own words (Tutorial 9, Activity 5).
     Point at evidence the marker can open: a figure, a test class, a file. -->

### 1. Name the architecture

### 2. Justify it with a quality

### 3. Show the evidence

### 4. State the trade-off

## Still to do

<!-- Your three most important Missing or Not sure items from the LO1–LO5 self-audit, each with a date. -->

1.
2.
3.
