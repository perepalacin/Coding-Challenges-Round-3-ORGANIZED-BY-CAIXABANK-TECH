package com.round3.realestate.payload.requests;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Data
public class ScrapeRequest {
    @NotNull(message = "Property URL is required")
    @Pattern(
            regexp = "^https://www\\.idealista\\.com/inmueble/.*$",
            message = "URL must follow this pattern: 'https://www.idealista.com/inmueble/'"
    )
    private String url;
    private boolean store;
}
