package org.sebsy.compta.web;

import org.sebsy.compta.service.Bon.BonDto;
import org.sebsy.compta.service.Bon.BonService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bons")
public class BonController {

    private final BonService service;
    public BonController(BonService service) { this.service = service; }

    @GetMapping("/{numero}")
    public BonDto lire(@PathVariable int numero) { return service.lire(numero); }
}