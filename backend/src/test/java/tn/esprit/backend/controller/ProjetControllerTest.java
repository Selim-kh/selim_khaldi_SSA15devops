package tn.esprit.backend.controller;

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
class ProjetControllerTest {

    @Mock IProjetService projetService;
    @InjectMocks ProjetController controller;

    @Test
    void addProjet_delegue_au_service() {
        Projet e = new Projet();
        when(projetService.addProjet(e)).thenReturn(e);
        assertSame(e, controller.addProjet(e));
    }

    @Test
    void updateProjet_delegue_au_service() {
        Projet e = new Projet();
        when(projetService.updateProjet(e)).thenReturn(e);
        assertSame(e, controller.updateProjet(e));
    }

    @Test
    void deleteProjet_delegue_au_service() {
        controller.deleteProjet(1L);
        verify(projetService).deleteProjet(1L);
    }

    @Test
    void getProjetById_delegue_au_service() {
        Projet e = new Projet();
        when(projetService.getProjetById(1L)).thenReturn(e);
        assertSame(e, controller.getProjetById(1L));
    }

    @Test
    void getAllProjets_delegue_au_service() {
        when(projetService.getAllProjets()).thenReturn(List.of(new Projet()));
        assertEquals(1, controller.getAllProjets().size());
    }
}
