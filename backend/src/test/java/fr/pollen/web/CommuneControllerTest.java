package fr.pollen.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import fr.pollen.domain.DailyConditions;
import fr.pollen.domain.Taxon;
import fr.pollen.model.Commune;
import fr.pollen.repository.CommuneRepository;
import fr.pollen.service.ConditionsService;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CommuneController.class)
@Import(CommuneControllerTest.FixedClock.class)
class CommuneControllerTest {

    @TestConfiguration
    static class FixedClock {
        @Bean
        Clock clock() {
            return Clock.fixed(Instant.parse("2026-04-20T08:00:00Z"), ZoneId.of("Europe/Paris"));
        }
    }

    @Autowired
    private MockMvc mvc;

    @MockBean
    private CommuneRepository communes;

    @MockBean
    private ConditionsService conditions;

    private final Commune lyon = new Commune("69123", "Lyon", "69001", 45.76, 4.84);

    @Test
    void searchReturnsMatchingCommunes() throws Exception {
        when(communes.findTop10ByNameContainingIgnoreCaseOrderByNameAsc("lyo")).thenReturn(List.of(lyon));
        mvc.perform(get("/api/communes").param("q", "lyo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].insee").value("69123"))
                .andExpect(jsonPath("$[0].name").value("Lyon"));
    }

    @Test
    void searchNeedsTwoCharacters() throws Exception {
        mvc.perform(get("/api/communes").param("q", " l "))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void pollensGivesEveryTaxonWithItsLevel() throws Exception {
        when(communes.findByInseeCode("69123")).thenReturn(Optional.of(lyon));
        when(conditions.forCommune(any(), any(), any())).thenReturn(List.of(
                new DailyConditions(LocalDate.of(2026, 4, 20), Map.of(Taxon.GRAMINEES, 35.0), null, null, null)));
        mvc.perform(get("/api/communes/69123/pollens").param("days", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].date").value("2026-04-20"))
                .andExpect(jsonPath("$[0].pollens.length()").value(Taxon.values().length))
                .andExpect(jsonPath("$[0].pollens[?(@.taxon=='GRAMINEES')].level").value(3));
    }

    @Test
    void unknownCommuneIs404() throws Exception {
        when(communes.findByInseeCode("00000")).thenReturn(Optional.empty());
        mvc.perform(get("/api/communes/00000")).andExpect(status().isNotFound());
    }

    @Test
    void daysOutOfRangeIs400() throws Exception {
        when(communes.findByInseeCode("69123")).thenReturn(Optional.of(lyon));
        mvc.perform(get("/api/communes/69123/pollens").param("days", "9")).andExpect(status().isBadRequest());
    }

    @Test
    @Disabled("POL-008")
    void searchIgnoresAccents() throws Exception {
        // « saint etienne » doit trouver « Saint-Étienne » (requête dédiée dans CommuneRepository).
        mvc.perform(get("/api/communes").param("q", "saint etienne"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].insee").value("42218"));
    }
}
