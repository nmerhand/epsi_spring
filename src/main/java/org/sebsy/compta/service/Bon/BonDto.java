package org.sebsy.compta.service.Bon;

import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Statut;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record BonDto(
        int numero,
        LocalDateTime date,
        String fournisseur,
        Statut statut,
        List<LigneDto> lignes,
        BigDecimal totalHt) {

    static BonDto de(Bon bon) {
        List<LigneDto> lignes = bon.getLignes().stream()
                .map(l -> new LigneDto(l.getArticle().getRef(), l.getArticle().getDesignation(),
                        l.getQuantite(), l.getMontant()))
                .toList();
        return new BonDto(bon.getNumero(), bon.getDateCommande(), bon.getFournisseur().getNom(),
                bon.getStatut(), lignes, bon.getMontant());
    }
}