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
class ProjetDetailleControllerTest {

    @Mock IProjetDetailleService projetDetailleService;
    @InjectMocks ProjetDetailleController controller;

    @Test
    void addProjetDetaille_delegue_au_service() {
        ProjetDetaille e = new ProjetDetaille();
        when(projetDetailleService.addProjetDetaille(e)).thenReturn(e);
        assertSame(e, controller.addProjetDetaille(e));
    }

    @Test
    void updateProjetDetaille_delegue_au_service() {
        ProjetDetaille e = new ProjetDetaille();
        when(projetDetailleService.updateProjetDetaille(e)).thenReturn(e);
        assertSame(e, controller.updateProjetDetaille(e));
    }

    @Test
    void deleteProjetDetaille_delegue_au_service() {
        controller.deleteProjetDetaille(1L);
        verify(projetDetailleService).deleteProjetDetaille(1L);
    }

    @Test
    void getProjetDetailleById_delegue_au_service() {
        ProjetDetaille e = new ProjetDetaille();
        when(projetDetailleService.getProjetDetailleById(1L)).thenReturn(e);
        assertSame(e, controller.getProjetDetailleById(1L));
    }

    @Test
    void getAllProjetsDetailles_delegue_au_service() {
        when(projetDetailleService.getAllProjetsDetailles()).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, controller.getAllProjetsDetailles().size());
    }

    @Test
    void getProjetDetaillesByProjet_delegue_au_service() {
        when(projetDetailleService.getProjetDetaillesByProjet(4L)).thenReturn(List.of(new ProjetDetaille()));
        assertEquals(1, controller.getProjetDetaillesByProjet(4L).size());
    }

    @Test
    void assignProjetDetailleToProjet_delegue_au_service() {
        ProjetDetaille e = new ProjetDetaille();
        when(projetDetailleService.assignProjetDetailleToProjet(1L, 2L)).thenReturn(e);
        assertSame(e, controller.assignProjetDetailleToProjet(1L, 2L));
    }
}
