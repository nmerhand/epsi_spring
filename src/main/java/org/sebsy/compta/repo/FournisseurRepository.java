package org.sebsy.compta.repo;

import org.sebsy.compta.domain.Fournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "fournisseurs")
public interface FournisseurRepository
        extends JpaRepository<Fournisseur,Long> {}
