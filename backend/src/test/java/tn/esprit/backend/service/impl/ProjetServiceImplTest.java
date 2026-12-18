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
class ProjetServiceImplTest {

    @Mock ProjetRepository projetRepository;

    @InjectMocks ProjetServiceImpl service;

    @Test
    void addProjet_sauvegarde() {
        Projet e = new Projet();
        when(projetRepository.save(e)).thenReturn(e);
        assertSame(e, service.addProjet(e));
        verify(projetRepository).save(e);
    }

    @Test
    void updateProjet_sauvegarde() {
        Projet e = new Projet();
        e.setId(1L);
        when(projetRepository.save(e)).thenReturn(e);
        assertSame(e, service.updateProjet(e));
    }

    @Test
    void deleteProjet_supprime() {
        service.deleteProjet(1L);
        verify(projetRepository).deleteById(1L);
    }

    @Test
    void getProjetById_trouve() {
        Projet e = new Projet();
        e.setId(1L);
        when(projetRepository.findById(1L)).thenReturn(Optional.of(e));
        assertSame(e, service.getProjetById(1L));
    }

    @Test
    void getProjetById_introuvable_retourne_null() {
        when(projetRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(service.getProjetById(99L));
    }

    @Test
    void getAllProjets_retourne_la_liste() {
        when(projetRepository.findAll()).thenReturn(List.of(new Projet(), new Projet()));
        assertEquals(2, service.getAllProjets().size());
    }
}
