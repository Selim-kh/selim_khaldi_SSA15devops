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
class EquipeServiceImplTest {

    @Mock EquipeRepository equipeRepository;
    @Mock EntrepriseRepository entrepriseRepository;
    @Mock ProjetRepository projetRepository;
    @InjectMocks EquipeServiceImpl service;

    @Test
    void addEquipe_sauvegarde() {
        Equipe e = new Equipe();
        when(equipeRepository.save(e)).thenReturn(e);
        assertSame(e, service.addEquipe(e));
        verify(equipeRepository).save(e);
    }

    @Test
    void updateEquipe_sauvegarde() {
        Equipe e = new Equipe();
        e.setId(1L);
        when(equipeRepository.save(e)).thenReturn(e);
        assertSame(e, service.updateEquipe(e));
    }

    @Test
    void deleteEquipe_supprime() {
        service.deleteEquipe(1L);
        verify(equipeRepository).deleteById(1L);
    }

    @Test
    void getEquipeById_trouve() {
        Equipe e = new Equipe();
        e.setId(1L);
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(e));
        assertSame(e, service.getEquipeById(1L));
    }

    @Test
    void getEquipeById_introuvable_retourne_null() {
        when(equipeRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getEquipeById(99L));
    }

    @Test
    void getAllEquipes_retourne_la_liste() {
        when(equipeRepository.findAll()).thenReturn(List.of(new Equipe(), new Equipe()));
        assertEquals(2, service.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise_retourne_les_equipes() {
        when(equipeRepository.findByEntrepriseId(5L)).thenReturn(List.of(new Equipe()));
        assertEquals(1, service.getEquipesByEntreprise(5L).size());
    }

    @Test
    void assignEquipeToEntreprise_affecte_l_entreprise() {
        Equipe equipe = new Equipe();
        Entreprise entreprise = new Entreprise();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(entrepriseRepository.findById(2L)).thenReturn(Optional.of(entreprise));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = service.assignEquipeToEntreprise(1L, 2L);

        assertSame(entreprise, resultat.getEntreprise());
    }

    @Test
    void assignEquipeToProjet_ajoute_le_projet() {
        Equipe equipe = new Equipe();
        Projet projet = new Projet();
        when(equipeRepository.findById(1L)).thenReturn(Optional.of(equipe));
        when(projetRepository.findById(3L)).thenReturn(Optional.of(projet));
        when(equipeRepository.save(equipe)).thenReturn(equipe);

        Equipe resultat = service.assignEquipeToProjet(1L, 3L);

        assertTrue(resultat.getProjets().contains(projet));
    }
}
