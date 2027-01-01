package com.mes.auth.service;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * JDK HttpClient implementation with explicit connect/request timeouts.
 */
@Component
public class JdkWebhookTransport implements WebhookTransport {

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    @Override
    public WebhookResponse send(String url, Map<String, String> headers, String body) {
        try {
            URI uri = URI.create(url);
            // Defense-in-depth SSRF guard (subscription validation should also block these).
            WebhookSubscriptionService.assertSafeWebhookDestination(uri);
            HttpRequest.Builder builder = HttpRequest.newBuilder(uri)
                    .timeout(Duration.ofSeconds(10))
                    .POST(HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
            if (headers != null) {
                headers.forEach(builder::header);
            }
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString());
            return new WebhookResponse(response.statusCode(), response.body());
        } catch (RuntimeException e) {
            // Preserve clear BizException messages (e.g. SSRF block) for delivery logs.
            if (e instanceof com.mes.common.exception.BizException) {
                throw e;
            }
            throw new IllegalStateException("Webhook request failed: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new IllegalStateException("Webhook request failed: " + e.getMessage(), e);
        }
    }
}
