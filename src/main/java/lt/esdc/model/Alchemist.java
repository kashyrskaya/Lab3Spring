package lt.esdc.model;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Alchemist {

    @NotBlank(message = "Alchemist ID is required")
    private String id; // This will match the X-Alchemist-ID header

    @NotBlank(message = "Alchemist name is required")
    private String name;

    @Min(value = 1, message = "Experience level must be at least 1")
    private int experienceLevel;

    private String specialty; // e.g., "Healing", "Poisons", "Transmutation"
}