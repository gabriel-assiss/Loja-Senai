package encomenda.projeto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import encomenda.projeto.entity.Role;
import encomenda.projeto.entity.Usuario;
import encomenda.projeto.repository.UsuarioRepository;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
class EncomendaIntegracaoTest {

  private static final AtomicLong EMAIL_SEQUENCE = new AtomicLong();

  @Autowired private MockMvc mockMvc;

  @Autowired private ObjectMapper objectMapper;

  @Autowired private UsuarioRepository usuarioRepository;

  @Test
  void endpointsProtegidosSemTokenRetornam401() throws Exception {
    mockMvc.perform(get("/encomendas")).andExpect(status().isUnauthorized());
    mockMvc.perform(get("/categorias")).andExpect(status().isUnauthorized());
  }

  @Test
  void loginComCredenciaisInvalidasRetorna401() throws Exception {
    mockMvc
        .perform(
            post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"invalido@teste.com\",\"senha\":\"errada\"}"))
        .andExpect(status().isUnauthorized());
  }

  @Test
  void somenteVendedorPodeGerenciarCategoriasEProdutos() throws Exception {
    Conta vendedor = criarConta(Role.VENDEDOR);
    Conta cliente = criarConta(Role.CLIENTE);

    long idCategoria = criarCategoria(vendedor.token(), "Categoria teste " + EMAIL_SEQUENCE.get());
    String categoriaAtualizada =
        objectMapper.writeValueAsString(Map.of("nome", "Categoria editada"));
    mockMvc
        .perform(
            put("/categorias/{id}", idCategoria)
                .header("Authorization", bearer(vendedor.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(categoriaAtualizada))
        .andExpect(status().isOk());

    long idProduto = criarProduto(vendedor.token(), idCategoria, "Produto teste");
    String produtoAtualizado =
        objectMapper.writeValueAsString(
            Map.of(
                "nome", "Produto editado",
                "statusProduto", "INATIVO",
                "idCategoria", idCategoria));

    JsonNode produto =
        objectMapper.readTree(
            mockMvc
                .perform(
                    put("/produtos/{id}", idProduto)
                        .header("Authorization", bearer(vendedor.token()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(produtoAtualizado))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString());
    assertEquals("Produto editado", produto.get("nome").asText());
    assertEquals("INATIVO", produto.get("statusProduto").asText());

    mockMvc
        .perform(
            post("/categorias")
                .header("Authorization", bearer(cliente.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Categoria proibida\"}"))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            put("/categorias/{id}", idCategoria)
                .header("Authorization", bearer(cliente.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"nome\":\"Tentativa\"}"))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            delete("/categorias/{id}", idCategoria)
                .header("Authorization", bearer(cliente.token())))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            post("/produtos")
                .header("Authorization", bearer(cliente.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(produtoAtualizado))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            put("/produtos/{id}", idProduto)
                .header("Authorization", bearer(cliente.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .content(produtoAtualizado))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            delete("/produtos/{id}", idProduto).header("Authorization", bearer(cliente.token())))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            delete("/categorias/{id}", idCategoria)
                .header("Authorization", bearer(vendedor.token())))
        .andExpect(status().isConflict());

    mockMvc
        .perform(
            delete("/produtos/{id}", idProduto).header("Authorization", bearer(vendedor.token())))
        .andExpect(status().isOk());

    mockMvc
        .perform(
            delete("/categorias/{id}", idCategoria)
                .header("Authorization", bearer(vendedor.token())))
        .andExpect(status().isOk());
  }

  @Test
  void clientesSoAcessamAsPropriasEncomendasEVendedoresPodemGerenciarTodas() throws Exception {
    Conta vendedor = criarConta(Role.VENDEDOR);
    Conta clienteDono = criarConta(Role.CLIENTE);
    Conta outroCliente = criarConta(Role.CLIENTE);

    long idCategoria =
        criarCategoria(vendedor.token(), "Categoria encomenda " + EMAIL_SEQUENCE.get());
    long idProduto = criarProduto(vendedor.token(), idCategoria, "Produto encomenda");
    long idEncomenda = criarEncomenda(clienteDono.token(), idProduto, "Pedido do cliente");

    JsonNode encomendasDono =
        lerJson(
            mockMvc
                .perform(get("/encomendas").header("Authorization", bearer(clienteDono.token())))
                .andExpect(status().isOk())
                .andReturn());
    assertEquals(1, encomendasDono.size());
    assertEquals(clienteDono.id(), encomendasDono.get(0).get("idCliente").asLong());

    JsonNode encomendasOutroCliente =
        lerJson(
            mockMvc
                .perform(get("/encomendas").header("Authorization", bearer(outroCliente.token())))
                .andExpect(status().isOk())
                .andReturn());
    assertEquals(0, encomendasOutroCliente.size());

    mockMvc
        .perform(
            get("/encomendas/{id}", idEncomenda)
                .header("Authorization", bearer(outroCliente.token())))
        .andExpect(status().isForbidden());
    mockMvc
        .perform(
            get("/encomendas/cliente/{idCliente}", clienteDono.id())
                .header("Authorization", bearer(outroCliente.token())))
        .andExpect(status().isForbidden());
    mockMvc
        .perform(
            delete("/encomendas/{id}", idEncomenda)
                .header("Authorization", bearer(outroCliente.token())))
        .andExpect(status().isForbidden());
    mockMvc
        .perform(
            patch("/encomendas/{id}/status?status=ENVIADA", idEncomenda)
                .header("Authorization", bearer(clienteDono.token())))
        .andExpect(status().isForbidden());

    mockMvc
        .perform(
            get("/encomendas/{id}", idEncomenda)
                .header("Authorization", bearer(clienteDono.token())))
        .andExpect(status().isOk());
    mockMvc
        .perform(
            get("/encomendas/cliente/{idCliente}", clienteDono.id())
                .header("Authorization", bearer(clienteDono.token())))
        .andExpect(status().isOk());

    long idEncomendaParaExclusaoDoCliente =
        criarEncomenda(clienteDono.token(), idProduto, "Pedido para exclusão pelo cliente");

    JsonNode encomendasVistasPeloVendedor =
        lerJson(
            mockMvc
                .perform(get("/encomendas").header("Authorization", bearer(vendedor.token())))
                .andExpect(status().isOk())
                .andReturn());
    boolean vendedorEncontraEncomendaDoCliente = false;
    for (JsonNode encomenda : encomendasVistasPeloVendedor) {
      if (encomenda.get("id").asLong() == idEncomenda) {
        vendedorEncontraEncomendaDoCliente = true;
        break;
      }
    }
    assertTrue(vendedorEncontraEncomendaDoCliente);

    mockMvc
        .perform(
            delete("/encomendas/{id}", idEncomendaParaExclusaoDoCliente)
                .header("Authorization", bearer(clienteDono.token())))
        .andExpect(status().isOk());

    JsonNode encomendaAtualizada =
        lerJson(
            mockMvc
                .perform(
                    patch("/encomendas/{id}/status?status=PRONTA_PARA_BUSCAR", idEncomenda)
                        .header("Authorization", bearer(vendedor.token())))
                .andExpect(status().isOk())
                .andReturn());
    assertEquals("PRONTA_PARA_BUSCAR", encomendaAtualizada.get("statusEncomenda").asText());
    assertNotNull(encomendaAtualizada.get("dataEntrega"));
    assertTrue(encomendaAtualizada.get("dataEntrega").isTextual());

    mockMvc
        .perform(
            delete("/produtos/{id}", idProduto).header("Authorization", bearer(vendedor.token())))
        .andExpect(status().isConflict());

    JsonNode encomendasClienteVistasPeloVendedor =
        lerJson(
            mockMvc
                .perform(
                    get("/encomendas/cliente/{idCliente}", clienteDono.id())
                        .header("Authorization", bearer(vendedor.token())))
                .andExpect(status().isOk())
                .andReturn());
    assertEquals(1, encomendasClienteVistasPeloVendedor.size());

    mockMvc
        .perform(
            delete("/encomendas/{id}", idEncomenda)
                .header("Authorization", bearer(vendedor.token())))
        .andExpect(status().isOk());
    mockMvc
        .perform(
            delete("/produtos/{id}", idProduto).header("Authorization", bearer(vendedor.token())))
        .andExpect(status().isOk());
  }

  private Conta criarConta(Role role) throws Exception {
    String email = "usuario" + EMAIL_SEQUENCE.incrementAndGet() + "@teste.com";
    String requisicao =
        objectMapper.writeValueAsString(
            Map.of("nome", "Usuário teste", "email", email, "senha", "123456", "role", "VENDEDOR"));

    MvcResult resultado =
        mockMvc
            .perform(
                post("/auth/cadastro").contentType(MediaType.APPLICATION_JSON).content(requisicao))
            .andExpect(status().isOk())
            .andReturn();

    JsonNode resposta = objectMapper.readTree(resultado.getResponse().getContentAsString());
    assertEquals("CLIENTE", resposta.get("role").asText());
    long id = resposta.get("idUsuario").asLong();

    if (role == Role.VENDEDOR) {
      Usuario usuario = usuarioRepository.findById(id).orElseThrow();
      usuario.setRole(Role.VENDEDOR);
      usuarioRepository.saveAndFlush(usuario);
    }

    return new Conta(id, resposta.get("token").asText());
  }

  private long criarCategoria(String token, String nome) throws Exception {
    MvcResult resultado =
        mockMvc
            .perform(
                post("/categorias")
                    .header("Authorization", bearer(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(Map.of("nome", nome))))
            .andExpect(status().isOk())
            .andReturn();
    return objectMapper.readTree(resultado.getResponse().getContentAsString()).get("id").asLong();
  }

  private long criarProduto(String token, long idCategoria, String nome) throws Exception {
    MvcResult resultado =
        mockMvc
            .perform(
                post("/produtos")
                    .header("Authorization", bearer(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(
                        objectMapper.writeValueAsString(
                            Map.of(
                                "nome", nome,
                                "statusProduto", "ATIVO",
                                "idCategoria", idCategoria))))
            .andExpect(status().isOk())
            .andReturn();
    return objectMapper.readTree(resultado.getResponse().getContentAsString()).get("id").asLong();
  }

  private long criarEncomenda(String token, long idProduto, String descricao) throws Exception {
    String body =
        objectMapper.writeValueAsString(
            Map.of(
                "descricao",
                descricao,
                "itensEncomenda",
                new Object[] {Map.of("idProduto", idProduto)}));
    MvcResult resultado =
        mockMvc
            .perform(
                post("/encomendas")
                    .header("Authorization", bearer(token))
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body))
            .andExpect(status().isOk())
            .andReturn();
    return objectMapper.readTree(resultado.getResponse().getContentAsString()).get("id").asLong();
  }

  private JsonNode lerJson(MvcResult resultado) throws Exception {
    return objectMapper.readTree(resultado.getResponse().getContentAsString());
  }

  private String bearer(String token) {
    return "Bearer " + token;
  }

  private record Conta(long id, String token) {}
}
