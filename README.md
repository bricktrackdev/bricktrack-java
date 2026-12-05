# BrickTrack Java SDK

The official Java SDK for the [BrickTrack](https://www.bricktrack.dev) LEGO price tracking API.

Track LEGO set prices with a scheduled watchlist, price history and alerts.

The SDK exposes **9 typed methods**, one per documented endpoint, each with a parameter builder, plus `clearTargetPrice()` and a generic `request()`. It uses `java.net.http.HttpClient` and Jackson.

## Requirements

- Java 17 or newer

## Installation

The SDK is not on Maven Central. Build it from source, which installs it in your local Maven repository:

```sh
git clone https://github.com/bricktrackdev/bricktrack-java.git
cd bricktrack-java
mvn -q install -DskipTests
```

Then add it to your project. Maven:

```xml
<dependency>
  <groupId>dev.bricktrack</groupId>
  <artifactId>bricktrack</artifactId>
  <version>0.3.0</version>
</dependency>
```

Gradle, with `mavenLocal()` in your repositories:

```kotlin
implementation("dev.bricktrack:bricktrack:0.3.0")
```

## Get your API key

[Sign up for BrickTrack](https://www.bricktrack.dev/signup) or sign in, then copy your API key from the [dashboard](https://www.bricktrack.dev/app). `BrickTrackClient.fromEnv()` reads the `BRICKTRACK_API_KEY` environment variable.

## Quick start

```java
import dev.bricktrack.ApiResponse;
import dev.bricktrack.BrickTrackClient;
import dev.bricktrack.params.SearchSetsParams;

BrickTrackClient client = BrickTrackClient.fromEnv();
ApiResponse response = client.searchSets(SearchSetsParams.builder().query("millennium falcon").build());
System.out.println(response.json().toPrettyString());
```

Parameter builders mirror the [API reference](https://www.bricktrack.dev/docs); `build()` checks required parameters. Use `response.as(MyType.class)` to map the JSON onto your own types.

## HTTP methods

Each method uses the HTTP verb of its endpoint. `GET` and `DELETE` send parameters in the query string; `POST` and `PATCH` send them as a JSON body, except `wait` on `/products/{id}/check`, which stays in the query string. Null values are never sent; to remove a product's target price, call `client.clearTargetPrice(id)`, which sends `{"target_price": null}`.

## Any endpoint

```java
ApiResponse response = client.request("GET", "/account", Map.of());
```

## Errors

```java
try {
  client.searchSets(SearchSetsParams.builder().query("millennium falcon").build());
} catch (BrickTrackApiException e) {
  System.err.println(e.status() + ": " + e.getMessage());
}
```

| Exception | When |
| --- | --- |
| `BrickTrackConfigurationException` | Missing API key, invalid options or unsupported method. |
| `BrickTrackSerializationException` | A required parameter is missing or a value can't be sent. |
| `BrickTrackTransportException` | Network failure, timeout or interruption. |
| `BrickTrackApiException` | Non-2xx status (`status()`, `errorMessage()`, `errorCode()` such as `insufficient_credits`, `responseBody()`, `rawResponse()`). |
| `BrickTrackResponseDecodingException` | A success response could not be decoded. |

All of them extend the unchecked `BrickTrackException`.

## Retries

Requests are retried up to 3 times after a network error, a `408`, `500`, `502`, `503` or `504`. Other statuses, such as `400`, `401`, `402`, `404` or `429`, and client-side timeouts are not retried: the API's rate limits last until the hour (or the day) is over, and on the free plan every retry would count as a request. The delay starts at 1 second and grows 1.5× per retry (capped at 30 seconds); a `Retry-After` header wins.

```java
BrickTrackClient client = BrickTrackClient.builder().maxRetries(5).retryDelay(Duration.ofMillis(500)).build();
client.searchSets(SearchSetsParams.builder().query("millennium falcon").build(), RequestOptions.builder().maxRetries(0).build()); // one request without retries
```

## Batch requests

`batch()` runs a function per item on 10 threads (`concurrency`) and returns one `BatchResult` per item, in input order. A failing item never stops the others.

```java
List<String> inputs = List.of("millennium falcon", "titanic", "botanical");
List<BatchResult<ApiResponse>> results = client.batch(inputs, 5, value ->
    client.searchSets(SearchSetsParams.builder().query(value).build()));
for (BatchResult<ApiResponse> result : results) {
  if (result.ok()) {
    System.out.println(result.value().json());
  } else {
    System.err.println(inputs.get(result.index()) + ": " + result.error().getMessage());
  }
}
```

| Constant | Default | Description |
| --- | --- | --- |
| `BrickTrackClient.DEFAULT_CONCURRENCY` | `10` | Tasks run at the same time by batch |
| `BrickTrackClient.DEFAULT_TIMEOUT` | `Duration.ofSeconds(120)` | Request timeout |
| `BrickTrackClient.MAX_RETRIES` | `3` | Retry attempts after a network error, a 408/5xx |
| `BrickTrackClient.RETRY_BACKOFF_FACTOR` | `1.5` | Exponential backoff multiplier |
| `BrickTrackClient.DEFAULT_RETRY_DELAY` | `Duration.ofSeconds(1)` | Delay before the first retry |

## Configuration

```java
BrickTrackClient client = BrickTrackClient.builder()
    .apiKey(System.getenv("BRICKTRACK_API_KEY"))
    .timeout(Duration.ofSeconds(60)) // default 120 s, null disables
    .header("X-Trace", "abc")
    .transport(BrickTrackTransport.fromHttpClient(myHttpClient)) // optional
    .build();
```

## Endpoints

9 methods, generated from the [OpenAPI document](https://www.bricktrack.dev/openapi.json).

| Method | HTTP | Description |
| --- | --- | --- |
| `checkProduct()` | POST `/products/{id}/check` | Asks for a check right away (1 credit), at most once per 5 minutes; earlier calls return the product unchanged. A paused product has to be… |
| `clearTargetPrice()` | PATCH `/products/{id}` | Removes the target price: sends `{"target_price": null}`. |
| `deleteProduct()` | DELETE `/products/{id}` | Removes the product and its price history. |
| `getAccount()` | GET `/account` | Your plan, the credits left (monthly allowance and packs), how many products you track and the credits they use per month, the credits each… |
| `getProduct()` | GET `/products/{id}` | The product's latest state and every price read of the period, oldest first. The history covers every read of this set number on this marke… |
| `getSetHistory()` | GET `/history` | Every price BrickTrack read for a set number on a marketplace over the period, whoever tracks it, oldest first, with the lowest, highest an… |
| `listProducts()` | GET `/products` | Your watchlist, newest first, with each product's latest state and its recent prices (trend). Filter with set_number (and marketplace) to k… |
| `searchSets()` | GET `/search` | LEGO sets matching a name, a theme or the start of a set number (up to 20, the biggest first), from BrickTrack's catalog of official sets,… |
| `trackProduct()` | POST `/products` | Adds a set number or a LEGO link to your watchlist. The first check runs in the background within seconds (checking is true until then): po… |
| `updateProduct()` | PATCH `/products/{id}` | Target price, drop alerts, check interval, or pause. Send only what changes. On the free plan, alerts (price drop, back in stock, target pr… |

## All BrickTrack SDKs

| SDK | Package | Install |
| --- | --- | --- |
| Node.js | [`@bricktrack/sdk`](https://www.npmjs.com/package/@bricktrack/sdk) | `npm install @bricktrack/sdk` |
| Python | [`bricktrack`](https://pypi.org/project/bricktrack/) | `pip install bricktrack` |
| Go | [`bricktrack-go`](https://pkg.go.dev/github.com/bricktrackdev/bricktrack-go) | `go get github.com/bricktrackdev/bricktrack-go` |
| .NET | [`BrickTrack`](https://www.nuget.org/packages/BrickTrack) | `dotnet add package BrickTrack` |
| Ruby | [`bricktrack`](https://rubygems.org/gems/bricktrack) | `gem install bricktrack` |
| PHP | [`bricktrack/sdk`](https://packagist.org/packages/bricktrack/sdk) | `composer require bricktrack/sdk` |
| Java | [`bricktrack-java`](https://github.com/bricktrackdev/bricktrack-java) | build from source, see its README |
| CLI | [`@bricktrack/cli`](https://www.npmjs.com/package/@bricktrack/cli) | `npm install -g @bricktrack/cli` |
| MCP server | [`@bricktrack/mcp`](https://www.npmjs.com/package/@bricktrack/mcp) | `npx -y @bricktrack/mcp` |

## Trademarks

LEGO® is a trademark of the LEGO Group of companies which does not sponsor, authorize or endorse this software.

## License

MIT — see [LICENSE](LICENSE).
