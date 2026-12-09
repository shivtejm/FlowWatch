
package com.example.FlowWatch.service;

import com.example.FlowWatch.entity.CheckResult;
import com.example.FlowWatch.entity.MonitoredEndpoint;
import com.example.FlowWatch.repository.CheckResultRepository;

import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.net.SocketTimeoutException;
import java.time.Instant;
import java.util.Locale;

@Service
public class HealthCheckService {

    private final CheckResultRepository checkResultRepository;
    private final RestClient restClient;

    public HealthCheckService(
            CheckResultRepository checkResultRepository,
            RestClient restClient) {

        this.checkResultRepository = checkResultRepository;
        this.restClient = restClient;
    }

    public CheckResult checkEndpoint(MonitoredEndpoint endpoint) {

        CheckResult result = new CheckResult();
        result.setEndpoint(endpoint);
        result.setCheckedAt(Instant.now());

        long startTime = System.nanoTime();

        Integer statusCode = null;
        boolean success = false;
        String errorMessage = null;

        try {
            String methodName = endpoint.getRequestMethod();

            if (methodName == null ||
                    !(methodName.equalsIgnoreCase("GET")
                            || methodName.equalsIgnoreCase("HEAD"))) {

                throw new IllegalArgumentException(
                        "Only GET and HEAD are supported");
            }

            HttpMethod method = HttpMethod.valueOf(
                    methodName.toUpperCase(Locale.ROOT));

            // Send the request without explicitly reading its body.
            statusCode = restClient
                    .method(method)
                    .uri(endpoint.getUrl())
                    .exchange((request, response) ->
                            response.getStatusCode().value());

            success = statusCode >= 200 && statusCode < 300;

            if (!success) {
                errorMessage = "HTTP response status: " + statusCode;
            }

        } catch (ResourceAccessException ex) {

            if (hasTimeoutCause(ex)) {
                errorMessage = "Request timed out";
            } else {
                errorMessage = "Network or connection error";
            }

        } catch (RestClientException ex) {

            errorMessage = "HTTP client error";

        } catch (IllegalArgumentException ex) {

            errorMessage = "Invalid request method or endpoint URL";

        } finally {

            long elapsedNanos = System.nanoTime() - startTime;
            long responseTimeMs = elapsedNanos / 1_000_000;

            result.setResponseTimeMs(responseTimeMs);
            result.setStatusCode(statusCode);
            result.setSuccess(success);
            result.setErrorMessage(errorMessage);
        }

        return checkResultRepository.save(result);
    }

    private boolean hasTimeoutCause(Throwable throwable) {

        Throwable current = throwable;

        while (current != null) {

            if (current instanceof SocketTimeoutException) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }
}
