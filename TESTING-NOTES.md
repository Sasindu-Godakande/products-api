# Testing notes (Tutorial 8)

Run every test the way the marker will: `./mvnw test` (Windows: `mvnw.cmd test`).

## What is tested

| Test class | Kind | Tests | Covers |
|---|---|---|---|
| `ProductTest` | JUnit | 2 | price rule through `PhysicalProduct` |
| `DigitalProductTest` | JUnit | 8 | price rule; discount boundaries 0, 0.10, 0.20, -0.01, 0.21; price unchanged after a rejected discount |
| `PhysicalProductTest` | JUnit | 3 | discount capped at 20%; negative rate rejected |
| `BundleProductTest` | JUnit | 1 | bundle summary lists item count and names |
| `InMemoryRepositoryTest` | JUnit, no Mockito | 5 | save assigns an id; unknown id is empty; delete; seed ids match their keys; explicit id not overwritten |
| `ProductServiceTest` | Mockito (`@Mock`, `@InjectMocks`, `verify`, `never()`) | 15 | every public service method, success and failure paths |
| `ProductControllerTest` | `@WebMvcTest` + `@MockitoBean` | 11 | status codes 200, 201, 204, 400, 404, 409 and the error JSON body |
| `ProductsApiApplicationTests` | `@SpringBootTest` | 1 | the application context starts |

Total: 46 tests.

## Justification

<!-- Write exactly three sentences in your own words (Tutorial 8, Activity 6):
     (a) what you tested and why, naming test classes and rules;
     (b) why the repository is mocked in ProductServiceTest;
     (c) what the coverage report showed, and what is still not tested. -->
