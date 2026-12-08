# Weather API (Java / Spring Boot)

A minimal REST API, modeled on Microsoft's ASP.NET Core "WeatherForecast" template, to show how a Spring Boot API is put together.

- Java 27
- Spring Boot 4.2.0
- Maven, run through the included wrapper (no Maven install needed)

## Running it

```powershell
.\mvnw.cmd spring-boot:run     # start on http://localhost:8080
.\mvnw.cmd test                # run the tests
```

On macOS or Linux, use `./mvnw` instead of `.\mvnw.cmd`.

With the app running, call the endpoint:

```
GET http://localhost:8080/weatherforecast
```

Or open [weatherapi.http](weatherapi.http) in VS Code (with the REST Client extension) and click **Send Request**.

Example response (the temperatures and summaries are random):

```json
[
  { "date": "2026-12-09", "temperatureC": 4, "summary": "Freezing", "temperatureF": 39 },
  { "date": "2026-12-10", "temperatureC": 48, "summary": "Mild", "temperatureF": 118 }
]
```

## Running it in Docker

```powershell
docker build -t weatherapi .
docker run --rm -p 8080:8080 weatherapi
```

The [Dockerfile](Dockerfile) has two stages:

1. **Build:** `eclipse-temurin:27-jdk` runs the Maven wrapper to produce the jar. Tests are skipped here because CI runs them before building the image.
2. **Run:** `eclipse-temurin:27-jre` gets only the jar and runs it as a non-root `app` user. The JDK, Maven and source code stay out of the final image.

[.dockerignore](.dockerignore) keeps `target/`, `.git` and other files the build doesn't need out of the build context.

## CI (GitHub Actions)

[.github/workflows/ci.yml](.github/workflows/ci.yml) runs on every push and pull request to `main`:

1. Sets up Java 27 (Temurin), with downloaded Maven dependencies cached between runs.
2. Runs `./mvnw -B verify`: compile, run the tests, build the jar.
3. Builds the Docker image to prove it builds. Nothing is pushed to a registry.

> `mvnw` must be stored in git as executable, or `./mvnw` fails on the Linux runner with "permission denied". When committing from Windows, set the flag with `git update-index --chmod=+x mvnw`.

## How it's put together

```
pom.xml                         ← dependencies and build settings (Maven)
mvnw / mvnw.cmd                 ← Maven wrapper: downloads Maven itself, so you don't install it
src/main/java/com/example/weatherapi/
  WeatherapiApplication.java    ← entry point (main); @SpringBootApplication finds and wires the classes below
  controller/WeatherForecastController.java  ← HTTP layer (thin)
  handler/GetWeatherForecastHandler.java     ← the logic that produces the data
  model/WeatherForecast.java                 ← the response shape (a Java record)
src/main/resources/application.properties    ← config (port, app name, etc.)
src/test/java/...               ← tests for the handler and the controller
weatherapi.http                 ← a sample request you can run from VS Code
Dockerfile / .dockerignore      ← container image build
.github/workflows/ci.yml        ← GitHub Actions pipeline
```

### How a request flows

`GET /weatherforecast` → the controller's `get()` → `handler.handle(5)` → a list of `WeatherForecast` records → Jackson turns it into JSON.

### How it maps to the Microsoft example

| Microsoft (C#) | This project |
|---|---|
| `Program.cs` with `builder.Build()` / `app.Run()` | [WeatherapiApplication.java](src/main/java/com/example/weatherapi/WeatherapiApplication.java) |
| `[ApiController]` + `[Route]` | `@RestController` + `@RequestMapping` in [WeatherForecastController.java](src/main/java/com/example/weatherapi/controller/WeatherForecastController.java) |
| `builder.Services.AddScoped<...>()` | `@Component` on [GetWeatherForecastHandler.java](src/main/java/com/example/weatherapi/handler/GetWeatherForecastHandler.java) (Spring finds and registers it automatically) |
| Constructor injection | Same idea: the controller's constructor receives the handler |
| `record WeatherForecast` | [WeatherForecast.java](src/main/java/com/example/weatherapi/model/WeatherForecast.java) |

### The thin-controller rule

The controller only maps the route and calls the handler. All the logic lives in the handler. Because of that, each layer can be tested on its own:

- [GetWeatherForecastHandlerTests](src/test/java/com/example/weatherapi/handler/GetWeatherForecastHandlerTests.java) is a plain unit test. It creates the handler directly and doesn't start Spring.
- [WeatherForecastControllerTests](src/test/java/com/example/weatherapi/controller/WeatherForecastControllerTests.java) starts only the web layer (`@WebMvcTest`) and replaces the handler with a mock (`@MockitoBean`). It checks the route and the JSON shape.

To get real data later, change the handler (for example, to call a weather service). The controller doesn't need to change.

### A Java detail: records and JSON

For records, Jackson (the library that writes the JSON) only includes the record's own fields: `date`, `temperatureC` and `summary`. The calculated `temperatureF()` method needs `@JsonProperty` to appear in the JSON.

## Notes

- When you run the tests you'll see a Mockito warning about "self-attaching". It's harmless and doesn't affect the tests.
- The project was generated with [Spring Initializr](https://start.spring.io). `HELP.md` is its generated reference-links file.
