package org.sebsy.compta.service;

import org.sebsy.compta.repo.ArticleRepository;
import org.sebsy.compta.repo.FournisseurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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
}