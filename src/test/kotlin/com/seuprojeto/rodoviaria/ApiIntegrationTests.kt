package com.seuprojeto.rodoviaria

import com.fasterxml.jackson.databind.ObjectMapper
import com.seuprojeto.rodoviaria.models.HorarioParada
import com.seuprojeto.rodoviaria.models.Onibus
import com.seuprojeto.rodoviaria.models.Parada
import com.seuprojeto.rodoviaria.repositories.HorarioParadaRepository
import com.seuprojeto.rodoviaria.repositories.MotoristaRepository
import com.seuprojeto.rodoviaria.repositories.OnibusRepository
import com.seuprojeto.rodoviaria.repositories.ParadaRepository
import com.seuprojeto.rodoviaria.repositories.PassageiroRepository
import com.seuprojeto.rodoviaria.repositories.TicketRepository
import com.seuprojeto.rodoviaria.repositories.ViagemRepository
import org.hamcrest.Matchers.startsWith
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.post
import java.time.LocalDate
import java.time.LocalTime

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTests {

    @Autowired lateinit var mockMvc: MockMvc
    @Autowired lateinit var objectMapper: ObjectMapper

    @Autowired lateinit var ticketRepo: TicketRepository
    @Autowired lateinit var viagemRepo: ViagemRepository
    @Autowired lateinit var horarioRepo: HorarioParadaRepository
    @Autowired lateinit var onibusRepo: OnibusRepository
    @Autowired lateinit var paradaRepo: ParadaRepository
    @Autowired lateinit var passageiroRepo: PassageiroRepository
    @Autowired lateinit var motoristaRepo: MotoristaRepository

    @BeforeEach
    fun limparBanco() {
        ticketRepo.deleteAll()
        viagemRepo.deleteAll()
        horarioRepo.deleteAll()
        onibusRepo.deleteAll()
        paradaRepo.deleteAll()
        passageiroRepo.deleteAll()
        motoristaRepo.deleteAll()
    }

    /** Cadastra um passageiro e devolve o id e o token JWT. */
    private fun cadastrarPassageiro(email: String = "ana@email.com", senha: String = "123456"): Pair<Long, String> {
        val resposta = mockMvc.post("/api/passageiros/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"nome":"Ana","email":"$email","senha":"$senha"}"""
        }.andExpect {
            status { isOk() }
        }.andReturn().response.contentAsString

        val json = objectMapper.readTree(resposta)
        return json["user"]["id"].asLong() to json["token"].asText()
    }

    @Test
    fun `cadastro e login devolvem token sem expor a senha`() {
        mockMvc.post("/api/passageiros/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"nome":"Ana","email":"ana@email.com","senha":"123456"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.token") { exists() }
            jsonPath("$.user.email") { value("ana@email.com") }
            jsonPath("$.user.senha") { doesNotExist() }
        }

        mockMvc.post("/api/passageiros/login") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"ana@email.com","senha":"123456"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.token") { exists() }
            jsonPath("$.user.senha") { doesNotExist() }
        }
    }

    @Test
    fun `login com senha errada ou email inexistente devolve 401`() {
        cadastrarPassageiro()

        mockMvc.post("/api/passageiros/login") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"ana@email.com","senha":"senha-errada"}"""
        }.andExpect { status { isUnauthorized() } }

        mockMvc.post("/api/passageiros/login") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"email":"ninguem@email.com","senha":"123456"}"""
        }.andExpect { status { isUnauthorized() } }
    }

    @Test
    fun `email ja cadastrado devolve 409`() {
        cadastrarPassageiro()

        mockMvc.post("/api/passageiros/register") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"nome":"Outra Ana","email":"ana@email.com","senha":"abcdef"}"""
        }.andExpect { status { isConflict() } }
    }

    @Test
    fun `rotas protegidas exigem token JWT`() {
        mockMvc.get("/api/onibus").andExpect { status { isForbidden() } }

        val (_, token) = cadastrarPassageiro()

        mockMvc.post("/api/onibus") {
            header("Authorization", "Bearer $token")
            contentType = MediaType.APPLICATION_JSON
            content = """{"placa":"ABC1D23","modelo":"Marcopolo Paradiso","capacidade":42}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.placa") { value("ABC1D23") }
        }

        mockMvc.get("/api/onibus") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isOk() }
            jsonPath("$[0].placa") { value("ABC1D23") }
        }
    }

    @Test
    fun `consulta de paradas e publica mas cadastro exige token`() {
        mockMvc.get("/api/paradas").andExpect { status { isOk() } }

        mockMvc.post("/api/paradas") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"nome":"Centro","rua":"Rua das Flores"}"""
        }.andExpect { status { isForbidden() } }
    }

    @Test
    fun `venda de passagem respeita a lotacao do onibus`() {
        val (passageiroId, token) = cadastrarPassageiro()

        val onibus = onibusRepo.save(Onibus(placa = "ABC1D23", modelo = "Marcopolo Paradiso", capacidade = 1))
        val origem = paradaRepo.save(Parada(nome = "Rodoviaria Central", rua = "Rua das Flores"))
        val destino = paradaRepo.save(Parada(nome = "Terminal Norte", rua = "Avenida Brasil"))
        val horario = horarioRepo.save(
            HorarioParada(parada = origem, onibus = onibus, data = LocalDate.now(), horario = LocalTime.of(8, 0))
        )

        val compra = """{"passageiroId":"$passageiroId","horarioParadaId":"${horario.id}","paradaDestinoId":"${destino.id}"}"""

        // Primeira compra ocupa o único assento
        mockMvc.post("/api/tickets/comprar") {
            header("Authorization", "Bearer $token")
            contentType = MediaType.APPLICATION_JSON
            content = compra
        }.andExpect {
            status { isOk() }
            jsonPath("$.assentoNumero") { value(1) }
            jsonPath("$.passageiro.senha") { doesNotExist() }
        }

        // Segunda compra no mesmo horário: ônibus lotado
        mockMvc.post("/api/tickets/comprar") {
            header("Authorization", "Bearer $token")
            contentType = MediaType.APPLICATION_JSON
            content = compra
        }.andExpect {
            status { isConflict() }
            jsonPath("$.erro") { value(startsWith("Sem assentos")) }
        }
    }

    @Test
    fun `viagem inexistente devolve 404 em vez de erro 500`() {
        val (_, token) = cadastrarPassageiro()

        mockMvc.post("/api/viagens/999/finalizar") {
            header("Authorization", "Bearer $token")
        }.andExpect {
            status { isNotFound() }
            jsonPath("$.erro") { exists() }
        }
    }

    @Test
    fun `documentacao OpenAPI esta disponivel sem token`() {
        mockMvc.get("/v3/api-docs").andExpect {
            status { isOk() }
            jsonPath("$.info.version") { value("1.0.0") }
        }
    }
}
