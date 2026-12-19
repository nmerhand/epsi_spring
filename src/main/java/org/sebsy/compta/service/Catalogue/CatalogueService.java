package org.sebsy.compta.service.Catalogue;

import org.sebsy.compta.domain.Article;
import org.sebsy.compta.domain.Fournisseur;
import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.FournisseurRepository;
import org.sebsy.compta.service.Conflit;
import org.sebsy.compta.service.Introuvable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Pageable;
import java.util.List;

import static org.sebsy.compta.service.Catalogue.ArticleDto.of;

@Service
@Transactional
public class CatalogueService {

    private final ArticleRepository articles;
    private final FournisseurRepository fournisseurs;


    public CatalogueService(ArticleRepository articles, FournisseurRepository fournisseurs) {
        this.articles = articles;
        this.fournisseurs = fournisseurs;
    }

    public List<ArticleDto> parFournisseur(Long id) {
        if (!fournisseurs.existsById(id)) {
            throw new Introuvable("Fournisseur " + id + " introuvable");
        }
        return articles.findByFournisseurIdOrderByPrixAsc(id)
                .stream()
                .map(ArticleDto::of)
                .toList();
    }
    
    public List<ArticleDto> tous() {
        return articles.findAllByOrderByRef()
                .stream()
                .map(ArticleDto::of)
                .toList();
    }

    public ArticleDto trouver(Long id) {
        return articles.findById(id)
                .map(ArticleDto::of)
                .orElseThrow(() -> new Introuvable("Article non trouvé"));
    }

    @Transactional(readOnly = true)
    public Page<ArticleDto> page(Pageable pageable) {
        return articles.findAll(pageable).map(ArticleDto::of);
    }

    public ArticleDto creer(NouvelArticle n) {
        Fournisseur fournisseur = fournisseurs.findById(n.fournisseurId())
                .orElseThrow(() -> new Introuvable("Fournisseur inconnu"));

        if (articles.existsByRef(n.ref())) {
            throw new Conflit("Un article de référence " + n.ref() + " existe déjà");
        }

        Article article = new Article(n.ref(), n.designation(), n.prix());
        fournisseur.ajouterArticle(article);

        Article enregistre = articles.save(article);
        return of(enregistre);
    }


}