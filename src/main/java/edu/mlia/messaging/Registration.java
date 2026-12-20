package edu.mlia.messaging;

import java.util.UUID;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record Registration(UUID id, String name, String email) {
    public record Input(@NotBlank @Size(max = 100) String name,
                        @NotBlank @Email @Size(max = 254) String email) {}
}
