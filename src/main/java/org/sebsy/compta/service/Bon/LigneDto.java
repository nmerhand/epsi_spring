package org.sebsy.compta.service.Bon;

import java.math.BigDecimal;

public record LigneDto(
        String ref,
        String designation,
        int quantite,
        BigDecimal montant) {
}
