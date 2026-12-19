package org.sebsy.compta.service.Bon;

import org.sebsy.compta.repo.BonRepository;
import org.sebsy.compta.service.Introuvable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BonService {

    private final BonRepository bons;
    public BonService(BonRepository bons) { this.bons = bons; }

    public BonDto lire(int numero) {
        return bons.findByNumero(numero)
                .map(BonDto::de)
                .orElseThrow(() -> new Introuvable("Bon " + numero));
    }
}