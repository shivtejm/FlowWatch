package com.example.FlowWatch.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class MonitoredEndpointDTO {

    @NotBlank(message = "Endpoint name is required")
    private String name;

    @NotBlank(message = "Endpoint URL is required")
    @Pattern(
            regexp = "^https?://.+$",
            message = "URL must start with http:// or https://"
    )
    private String url;

    @NotBlank(message = "Request method is required")
    @Pattern(
            regexp = "GET|POST|PUT|PATCH|DELETE|HEAD",
            flags = Pattern.Flag.CASE_INSENSITIVE,
            message = "Request method must be GET, POST, PUT, PATCH, or DELETE"
    )
    private String requestMethod = "GET";

    private String environment;

    @NotNull(message = "Interval is required")
    @Min(value = 1, message = "Interval must be at least 1 minute")
    private Integer intervalMinutes = 5;

    @NotNull(message = "Timeout is required")
    @Min(value = 100, message = "Timeout must be at least 100 milliseconds")
    private Integer timeoutMs = 5000;

    private Boolean enabled = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getRequestMethod() {
        return requestMethod;
    }

    public void setRequestMethod(String requestMethod) {
        this.requestMethod = requestMethod;
    }

    public String getEnvironment() {
        return environment;
    }

    public void setEnvironment(String environment) {
        this.environment = environment;
    }

    public Integer getIntervalMinutes() {
        return intervalMinutes;
    }

    public void setIntervalMinutes(Integer intervalMinutes) {
        this.intervalMinutes = intervalMinutes;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
