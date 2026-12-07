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
class EntrepriseControllerTest {

    @Mock IEntrepriseService entrepriseService;
    @InjectMocks EntrepriseController controller;

    @Test
    void addEntreprise_delegue_au_service() {
        Entreprise e = new Entreprise();
        when(entrepriseService.addEntreprise(e)).thenReturn(e);
        assertSame(e, controller.addEntreprise(e));
    }

    @Test
    void updateEntreprise_delegue_au_service() {
        Entreprise e = new Entreprise();
        when(entrepriseService.updateEntreprise(e)).thenReturn(e);
        assertSame(e, controller.updateEntreprise(e));
    }

    @Test
    void deleteEntreprise_delegue_au_service() {
        controller.deleteEntreprise(1L);
        verify(entrepriseService).deleteEntreprise(1L);
    }

    @Test
    void getEntrepriseById_delegue_au_service() {
        Entreprise e = new Entreprise();
        when(entrepriseService.getEntrepriseById(1L)).thenReturn(e);
        assertSame(e, controller.getEntrepriseById(1L));
    }

    @Test
    void getAllEntreprises_delegue_au_service() {
        when(entrepriseService.getAllEntreprises()).thenReturn(List.of(new Entreprise()));
        assertEquals(1, controller.getAllEntreprises().size());
    }
}
