package org.sebsy.compta.service.Bon;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record NouveauBon(
        @NotNull Long fournisseurId,
        @NotEmpty @Valid List<NouvelleLigne> lignes) {

}
