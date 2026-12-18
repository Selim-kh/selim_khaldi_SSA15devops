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
class EntrepriseServiceImplTest {

    @Mock EntrepriseRepository entrepriseRepository;

    @InjectMocks EntrepriseServiceImpl service;

    @Test
    void addEntreprise_sauvegarde() {
        Entreprise e = new Entreprise();
        when(entrepriseRepository.save(e)).thenReturn(e);
        assertSame(e, service.addEntreprise(e));
        verify(entrepriseRepository).save(e);
    }

    @Test
    void updateEntreprise_sauvegarde() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        when(entrepriseRepository.save(e)).thenReturn(e);
        assertSame(e, service.updateEntreprise(e));
    }

    @Test
    void deleteEntreprise_supprime() {
        service.deleteEntreprise(1L);
        verify(entrepriseRepository).deleteById(1L);
    }

    @Test
    void getEntrepriseById_trouve() {
        Entreprise e = new Entreprise();
        e.setId(1L);
        when(entrepriseRepository.findById(1L)).thenReturn(Optional.of(e));
        assertSame(e, service.getEntrepriseById(1L));
    }

    @Test
    void getEntrepriseById_introuvable_retourne_null() {
        when(entrepriseRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getEntrepriseById(99L));
    }

    @Test
    void getAllEntreprises_retourne_la_liste() {
        when(entrepriseRepository.findAll()).thenReturn(List.of(new Entreprise(), new Entreprise()));
        assertEquals(2, service.getAllEntreprises().size());
    }
}
