package org.sebsy.compta.web;

import jakarta.validation.Valid;
import org.sebsy.compta.service.Bon.BonDto;
import org.sebsy.compta.service.Bon.BonService;
import org.sebsy.compta.service.Bon.NouveauBon;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/bons")
public class BonController {

    private final BonService service;
    public BonController(BonService service) { this.service = service; }

    @GetMapping("/{numero}")
    public BonDto lire(@PathVariable int numero) { return service.lire(numero); }

    @PostMapping
    public ResponseEntity<BonDto> creer(@Valid @RequestBody NouveauBon demande) {
        BonDto bon = service.creer(demande);
        return ResponseEntity.created(URI.create("/api/bons/" + bon.numero())).body(bon);
    }
}