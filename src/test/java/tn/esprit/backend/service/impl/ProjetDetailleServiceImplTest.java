package tn.esprit.backend.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.backend.entity.*;
import tn.esprit.backend.repository.*;
import tn.esprit.backend.service.*;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProjetDetailleServiceImplTest {

    @Mock ProjetDetailleRepository projetDetailleRepository;
    @Mock ProjetRepository projetRepository;
    @InjectMocks ProjetDetailleServiceImpl service;

    @Test
    void addProjetDetaille_sauvegarde() {
        ProjetDetaille e = new ProjetDetaille();
        when(projetDetailleRepository.save(e)).thenReturn(e);
        assertSame(e, service.addProjetDetaille(e));
        verify(projetDetailleRepository).save(e);
    }

    @Test
    void updateProjetDetaille_sauvegarde() {
        ProjetDetaille e = new ProjetDetaille();
        e.setId(1L);
        when(projetDetailleRepository.save(e)).thenReturn(e);
        assertSame(e, service.updateProjetDetaille(e));
    }

    @Test
    void deleteProjetDetaille_supprime() {
        service.deleteProjetDetaille(1L);
        verify(projetDetailleRepository).deleteById(1L);
    }

    @Test
    void getProjetDetailleById_trouve() {
        ProjetDetaille e = new ProjetDetaille();
        e.setId(1L);
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(e));
        assertSame(e, service.getProjetDetailleById(1L));
    }

    @Test
    void getProjetDetailleById_introuvable_retourne_null() {
        when(projetDetailleRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getProjetDetailleById(99L));
    }

    @Test
    void getAllProjetsDetailles_retourne_la_liste() {
        when(projetDetailleRepository.findAll()).thenReturn(List.of(new ProjetDetaille(), new ProjetDetaille()));
        assertEquals(2, service.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet_retourne_les_details() {
        when(projetDetailleRepository.findByProjetId(4L)).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, service.getProjetDetaillesByProjet(4L).size());
    }

    @Test
    void assignProjetDetailleToProjet_affecte_le_projet() {
        ProjetDetaille detail = new ProjetDetaille();
        Projet projet = new Projet();
        when(projetDetailleRepository.findById(1L)).thenReturn(Optional.of(detail));
        when(projetRepository.findById(2L)).thenReturn(Optional.of(projet));
        when(projetDetailleRepository.save(detail)).thenReturn(detail);

        ProjetDetaille resultat = service.assignProjetDetailleToProjet(1L, 2L);

        assertSame(projet, resultat.getProjet());
    }
}
