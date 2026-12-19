package org.sebsy.compta.service.Bon;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record NouvelleLigne(
        @NotNull Long articleId,
        @Positive int quantite) {

}