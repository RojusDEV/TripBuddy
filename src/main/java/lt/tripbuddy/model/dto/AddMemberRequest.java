package lt.tripbuddy.model.dto;

import jakarta.validation.constraints.NotBlank;

public record AddMemberRequest(
        @NotBlank(message = "Nario vardas privalomas") String name
) {}
