package com.seuprojeto.rodoviaria.controllers

import com.seuprojeto.rodoviaria.dto.ViagemDTO
import com.seuprojeto.rodoviaria.mappers.ViagemMapper
import com.seuprojeto.rodoviaria.models.Viagem
import com.seuprojeto.rodoviaria.repositories.MotoristaRepository
import com.seuprojeto.rodoviaria.repositories.ParadaRepository
import com.seuprojeto.rodoviaria.repositories.ViagemRepository
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/viagens")
class ViagemController(
    val repo: ViagemRepository,
    val paradaRepo: ParadaRepository,
    val motoristaRepo: MotoristaRepository
) {

    // ------------------------------------------------------------
    // 1. Criar viagem (motorista opcional)
    // ------------------------------------------------------------
    @PostMapping
    fun criar(@RequestBody body: Map<String, Long?>): ViagemDTO {
        val paradaInicial = paradaRepo.findById(body["paradaInicial"]!!).orElseThrow()
        val paradaFinal = paradaRepo.findById(body["paradaFinal"]!!).orElseThrow()

        val motoristaId = body["motoristaId"]
        val motorista = motoristaId?.let { motoristaRepo.findById(it).orElse(null) }

        val viagem = repo.save(
            Viagem(
                paradaInicial = paradaInicial,
                paradaFinal = paradaFinal,
                motorista = motorista,
                status = if (motorista != null) "em_andamento" else "disponivel"
            )
        )

        return ViagemMapper.toDTO(viagem)
    }

    // ------------------------------------------------------------
    // 2. Assumir uma viagem
    // ------------------------------------------------------------
    @PostMapping("/{id}/assumir")
    fun assumir(@PathVariable id: Long, @RequestBody body: Map<String, Long>): ViagemDTO {
        val viagem = repo.findById(id).orElseThrow()
        val motorista = motoristaRepo.findById(body["motoristaId"]!!).orElseThrow()

        viagem.motorista = motorista
        viagem.status = "em_andamento"

        return ViagemMapper.toDTO(repo.save(viagem))
    }

    // ------------------------------------------------------------
    // 3. Finalizar viagem
    // ------------------------------------------------------------
    @PostMapping("/{id}/finalizar")
    fun finalizar(@PathVariable id: Long): ViagemDTO {
        val viagem = repo.findById(id).orElseThrow()
        viagem.status = "finalizada"
        return ViagemMapper.toDTO(repo.save(viagem))
    }

    // ------------------------------------------------------------
    // 4. Filtrar por status
    // ------------------------------------------------------------
    @GetMapping
    fun listar(@RequestParam(required = false) status: String?): List<ViagemDTO> {
        val viagens = if (status != null)
            repo.findByStatus(status)
        else
            repo.findAll()

        return viagens.map { ViagemMapper.toDTO(it) }
    }

    // ------------------------------------------------------------
    // 5. Listar viagens aguardando motorista
    // ------------------------------------------------------------
    @GetMapping("/aguardando")
    fun aguardandoMotorista(): List<ViagemDTO> {
        return repo.findByStatus("disponivel").map { ViagemMapper.toDTO(it) }
    }

    // ------------------------------------------------------------
    // 6. Buscar viagens por trecho (nome da parada)
    // ------------------------------------------------------------
    @GetMapping("/buscar")
    fun buscarPorTrecho(
        @RequestParam origem: String,
        @RequestParam destino: String
    ): List<ViagemDTO> {
        val viagens = repo.buscarPorTrecho(origem, destino)
        return viagens.map { ViagemMapper.toDTO(it) }
    }

    // ------------------------------------------------------------
    // 7. Atualizar motorista da viagem (troca)
    // ------------------------------------------------------------
    @PutMapping("/{id}/motorista")
    fun trocarMotorista(
        @PathVariable id: Long,
        @RequestBody body: Map<String, Long>
    ): ViagemDTO {
        val viagem = repo.findById(id).orElseThrow()
        val motorista = motoristaRepo.findById(body["motoristaId"]!!).orElseThrow()

        viagem.motorista = motorista

        return ViagemMapper.toDTO(repo.save(viagem))
    }

    // ------------------------------------------------------------
    // 8. Deletar viagem
    // ------------------------------------------------------------
    @DeleteMapping("/{id}")
    fun deletar(@PathVariable id: Long) {
        repo.deleteById(id)
    }
}
