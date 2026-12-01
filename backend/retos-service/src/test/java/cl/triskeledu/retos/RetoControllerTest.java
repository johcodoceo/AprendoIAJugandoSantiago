package cl.triskeledu.retos;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RetoControllerTest {
    @Autowired MockMvc mvc;
    @Test void listaConDatosIniciales() throws Exception {
        mvc.perform(get("/api/retos")).andExpect(status().isOk()).andExpect(jsonPath("$[0].titulo").exists());
    }
    @Test void flujoCrudCompleto() throws Exception {
        String nuevo = "{\"titulo\":\"Aprender\",\"descripcion\":\"Leer un código QR\",\"lugar\":\"Santiago\",\"completado\":false}";
        String json = mvc.perform(post("/api/retos").contentType(MediaType.APPLICATION_JSON).content(nuevo))
            .andExpect(status().isCreated()).andExpect(jsonPath("$.titulo").value("Aprender"))
            .andReturn().getResponse().getContentAsString();
        long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(json).path("id").asLong();
        mvc.perform(get("/api/retos/" + id)).andExpect(status().isOk());
        mvc.perform(put("/api/retos/" + id).contentType(MediaType.APPLICATION_JSON)
            .content("{\"titulo\":\"Terminado\",\"descripcion\":\"Hecho\",\"lugar\":\"Santiago\",\"completado\":true}"))
            .andExpect(status().isOk()).andExpect(jsonPath("$.completado").value(true));
        mvc.perform(delete("/api/retos/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/retos/" + id)).andExpect(status().isNotFound());
    }
    @Test void rechazaCamposVacios() throws Exception {
        mvc.perform(post("/api/retos").contentType(MediaType.APPLICATION_JSON)
            .content("{\"titulo\":\"\",\"descripcion\":\"X\",\"lugar\":\"Santiago\",\"completado\":false}"))
            .andExpect(status().isBadRequest());
    }
    @Test void noEliminaInexistentes() throws Exception {
        mvc.perform(delete("/api/retos/99999999")).andExpect(status().isNotFound());
    }
}
