package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ObservationItem {

    @NotNull
    @Schema(description = "64-bit hash of host", example = "100")
    private Long hostHash;

    @NotNull
    @Schema(description = "64-bit hash of normalized endpoint path", example = "200")
    private Long endpointHash;

    @NotNull
    @Schema(description = "64-bit hash of host + method + location + paramName", example = "300")
    private Long contextHash;

    @NotNull
    @Schema(description = "64-bit hash of HTTP method", example = "400")
    private Long methodHash;

    @NotNull
    @Schema(description = "Location where parameter was observed", example = "query")
    private ParamLocation location;

    @NotBlank
    @Size(max = 256)
    @Schema(description = "Original case-sensitive parameter name", example = "redirect_uri")
    private String paramName;

    public Long getHostHash() {
        return hostHash;
    }

    public void setHostHash(Long hostHash) {
        this.hostHash = hostHash;
    }

    public Long getEndpointHash() {
        return endpointHash;
    }

    public void setEndpointHash(Long endpointHash) {
        this.endpointHash = endpointHash;
    }

    public Long getContextHash() {
        return contextHash;
    }

    public void setContextHash(Long contextHash) {
        this.contextHash = contextHash;
    }

    public Long getMethodHash() {
        return methodHash;
    }

    public void setMethodHash(Long methodHash) {
        this.methodHash = methodHash;
    }

    public ParamLocation getLocation() {
        return location;
    }

    public void setLocation(ParamLocation location) {
        this.location = location;
    }

    public String getParamName() {
        return paramName;
    }

    public void setParamName(String paramName) {
        this.paramName = paramName;
    }
}
