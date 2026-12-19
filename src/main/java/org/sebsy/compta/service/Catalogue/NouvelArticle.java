package org.sebsy.compta.service.Catalogue;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record NouvelArticle(
        @NotBlank
        @Size(max = 13)
        String ref,

        @NotBlank
        String designation,

        @NotNull
        @PositiveOrZero
        BigDecimal prix,

        @NotNull
        Long fournisseurId) {
}
