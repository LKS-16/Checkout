package com.delivery.promocoesdelivery;


import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CupomApiTest {
    @Autowired MockMvc mvc;

    private ResultActions criar(String json) throws Exception {
        return mvc.perform(post("/cupons").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions validar(String codigo, long subtotal) throws Exception {
        return mvc.perform(post("/cupons/validar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"codigo\":\"" + codigo + "\",\"subtotalCentavos\":" + subtotal + "}"));
    }

    private ResultActions consumir(String codigo, long subtotal) throws Exception {
        return mvc.perform(post("/cupons/" + codigo + "/consumir").contentType(MediaType.APPLICATION_JSON)
                .content("{\"subtotalCentavos\":" + subtotal + "}"));
    }

    @Test
    void crudCompleto() throws Exception {
        criar("""
                {"codigo":"crud10","tipo":"PERCENTUAL","valor":10}""")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo").value("CRUD10"));

        mvc.perform(get("/cupons/crud10")).andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("PERCENTUAL"));

        mvc.perform(put("/cupons/CRUD10").contentType(MediaType.APPLICATION_JSON).content("""
                {"codigo":"CRUD10","tipo":"FIXO","valor":500,"ativo":false}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipo").value("FIXO"))
                .andExpect(jsonPath("$.ativo").value(false));

        mvc.perform(get("/cupons")).andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.codigo=='CRUD10')]").exists());

        mvc.perform(delete("/cupons/CRUD10")).andExpect(status().isNoContent());
        mvc.perform(get("/cupons/CRUD10")).andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value(true));
    }

    @Test
    void percentualComMinimo() throws Exception {
        criar("""
                {"codigo":"P10","tipo":"PERCENTUAL","valor":10,"valorMinimoCentavos":1000}""")
                .andExpect(status().isCreated());
        validar("P10", 5000).andExpect(status().isOk())
                .andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.descontoCentavos").value(500));
        validar("p10", 500).andExpect(jsonPath("$.valido").value(false));
    }

    @Test
    void fixoNuncaPassaDoSubtotal() throws Exception {
        criar("""
                {"codigo":"F50","tipo":"FIXO","valor":5000}""").andExpect(status().isCreated());
        validar("F50", 3000).andExpect(jsonPath("$.descontoCentavos").value(3000));
    }

    @Test
    void cuponsInvalidos() throws Exception {
        validar("NAOEXISTE", 1000).andExpect(jsonPath("$.valido").value(false));
        consumir("NAOEXISTE", 1000).andExpect(jsonPath("$.valido").value(false));

        criar("""
                {"codigo":"VELHO","tipo":"FIXO","valor":100,"validade":"2020-01-01T00:00:00Z"}""")
                .andExpect(status().isCreated());
        validar("VELHO", 1000).andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.mensagem").value("Cupom expirado"));

        criar("""
                {"codigo":"OFF","tipo":"FIXO","valor":100,"ativo":false}""").andExpect(status().isCreated());
        validar("OFF", 1000).andExpect(jsonPath("$.mensagem").value("Cupom inativo"));
    }

    @Test
    void consumirEsgotaOsUsos() throws Exception {
        criar("""
                {"codigo":"UNICO","tipo":"FIXO","valor":300,"usosMaximos":1}""").andExpect(status().isCreated());
        consumir("UNICO", 2000).andExpect(jsonPath("$.valido").value(true))
                .andExpect(jsonPath("$.descontoCentavos").value(300));
        consumir("UNICO", 2000).andExpect(jsonPath("$.valido").value(false))
                .andExpect(jsonPath("$.mensagem").value("Cupom esgotado"));
        mvc.perform(get("/cupons/UNICO")).andExpect(jsonPath("$.usosAtuais").value(1));
    }

    @Test
    void errosDeRequisicao() throws Exception {
        criar("""
                {"codigo":"DUP","tipo":"FIXO","valor":100}""").andExpect(status().isCreated());
        criar("""
                {"codigo":"DUP","tipo":"FIXO","valor":100}""").andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value(true));
        criar("""
                {"codigo":"PCT","tipo":"PERCENTUAL","valor":150}""").andExpect(status().isBadRequest());
        criar("""
                {"tipo":"FIXO","valor":100}""").andExpect(status().isBadRequest());
        criar("{json quebrado").andExpect(status().isBadRequest());
        mvc.perform(patch("/cupons/DUP")).andExpect(status().isMethodNotAllowed())
                .andExpect(jsonPath("$.erro").value(true));
    }
}
