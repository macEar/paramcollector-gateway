package com.macear.paramcollector.gateway.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Location where parameter was observed")
public enum ParamLocation {
    query,
    body_form,
    json,
    xml,
    multipart,
    header,
    cookie,
    path
}
