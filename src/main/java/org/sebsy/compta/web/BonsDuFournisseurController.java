package org.sebsy.compta.web;

import org.sebsy.compta.service.Bon.BonDto;
import org.sebsy.compta.service.Bon.BonService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class BonsDuFournisseurController {

    private final BonService service;

    public BonsDuFournisseurController(BonService service) {
        this.service = service;
    }

    @GetMapping("/api/fournisseurs/{id}/bons")
    public PagedModel<BonDto> bons(@PathVariable long id, Pageable pageable) {
        return new PagedModel<>(service.parFournisseur(id, pageable));
    }
}