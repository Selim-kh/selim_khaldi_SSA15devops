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
class EquipeControllerTest {

    @Mock IEquipeService equipeService;
    @InjectMocks EquipeController controller;

    @Test
    void addEquipe_delegue_au_service() {
        Equipe e = new Equipe();
        when(equipeService.addEquipe(e)).thenReturn(e);
        assertSame(e, controller.addEquipe(e));
    }

    @Test
    void updateEquipe_delegue_au_service() {
        Equipe e = new Equipe();
        when(equipeService.updateEquipe(e)).thenReturn(e);
        assertSame(e, controller.updateEquipe(e));
    }

    @Test
    void deleteEquipe_delegue_au_service() {
        controller.deleteEquipe(1L);
        verify(equipeService).deleteEquipe(1L);
    }

    @Test
    void getEquipeById_delegue_au_service() {
        Equipe e = new Equipe();
        when(equipeService.getEquipeById(1L)).thenReturn(e);
        assertSame(e, controller.getEquipeById(1L));
    }

    @Test
    void getAllEquipes_delegue_au_service() {
        when(equipeService.getAllEquipes()).thenReturn(List.of(new Equipe()));
        assertEquals(1, controller.getAllEquipes().size());
    }

    @Test
    void getEquipesByEntreprise_delegue_au_service() {
        when(equipeService.getEquipesByEntreprise(5L)).thenReturn(List.of(new Equipe()));
        assertEquals(1, controller.getEquipesByEntreprise(5L).size());
    }

    @Test
    void assignEquipeToEntreprise_delegue_au_service() {
        Equipe e = new Equipe();
        when(equipeService.assignEquipeToEntreprise(1L, 2L)).thenReturn(e);
        assertSame(e, controller.assignEquipeToEntreprise(1L, 2L));
    }

    @Test
    void assignEquipeToProjet_delegue_au_service() {
        Equipe e = new Equipe();
        when(equipeService.assignEquipeToProjet(1L, 3L)).thenReturn(e);
        assertSame(e, controller.assignEquipeToProjet(1L, 3L));
    }
}
