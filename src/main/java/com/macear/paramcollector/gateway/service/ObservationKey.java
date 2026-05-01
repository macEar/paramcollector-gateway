package com.macear.paramcollector.gateway.service;

import com.macear.paramcollector.gateway.dto.ParamLocation;

public record ObservationKey(
        long hostHash,
        long endpointHash,
        long contextHash,
        long methodHash,
        ParamLocation location,
        String paramName
) {
}
