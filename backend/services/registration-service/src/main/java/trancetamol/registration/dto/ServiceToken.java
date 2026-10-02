package trancetamol.registration.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record ServiceToken(

        @JsonProperty("access_token")
        String accessToken

) {}