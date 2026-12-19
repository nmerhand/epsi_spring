package org.sebsy.compta.service.Bon;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Bon;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.BonRepository;
import org.sebsy.compta.repo.FournisseurRepository;
import org.sebsy.compta.service.Conflit;
import org.sebsy.compta.service.Introuvable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
public class BonService {

    private final BonRepository bons;
    private final ArticleRepository articles;
    private final FournisseurRepository fournisseurs;
    public BonService(BonRepository bons, ArticleRepository articles, FournisseurRepository fournisseurs) {
        this.bons = bons;
        this.articles = articles;
        this.fournisseurs = fournisseurs;
    }

    public BonDto lire(int numero) {
        return bons.findByNumero(numero)
                .map(BonDto::de)
                .orElseThrow(() -> new Introuvable("Bon " + numero));
    }

    @Transactional
    public BonDto creer(NouveauBon demande) {
        Fournisseur fournisseur = fournisseurs.findById(demande.fournisseurId())
                .orElseThrow(() -> new Introuvable("Fournisseur " + demande.fournisseurId()));

        Bon bon = new Bon(bons.numeroMax() + 1, LocalDateTime.now(), fournisseur);

        for (NouvelleLigne l : demande.lignes()) {
            Article article = articles.findById(l.articleId())
                    .orElseThrow(() -> new Introuvable("Article " + l.articleId()));
            if (!article.getFournisseur().equals(fournisseur)) {
                throw new Conflit("L'article " + article.getRef()
                        + " est vendu par un autre fournisseur");
            }
            try {
                bon.ajouterLigne(article, l.quantite());
            } catch (IllegalStateException e) {
                throw new Conflit("L'article " + article.getRef() + " figure sur deux lignes");
            }
        }
        return BonDto.de(bons.save(bon));
    }

    public Page<BonDto> parFournisseur(long fournisseurId, Pageable pageable) {
        if (!fournisseurs.existsById(fournisseurId)) {
            throw new Introuvable("Fournisseur " + fournisseurId);
        }
        return bons.findByFournisseurId(fournisseurId, pageable).map(BonDto::de);
    }
}