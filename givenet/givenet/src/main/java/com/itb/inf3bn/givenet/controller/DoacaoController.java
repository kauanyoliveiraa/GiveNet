package com.itb.inf3bn.givenet.controller;

import com.itb.inf3bn.givenet.config.AdminCheck;
import com.itb.inf3bn.givenet.dto.DoacaoDTO;
import com.itb.inf3bn.givenet.model.entity.AuditLog;
import com.itb.inf3bn.givenet.model.entity.Doacao;
import com.itb.inf3bn.givenet.model.entity.DoacaoStatusHistory;
import com.itb.inf3bn.givenet.model.entity.Ong;
import com.itb.inf3bn.givenet.repository.AuditLogRepository;
import com.itb.inf3bn.givenet.repository.DoacaoRepository;
import com.itb.inf3bn.givenet.repository.DoacaoStatusHistoryRepository;
import com.itb.inf3bn.givenet.repository.OngRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/doacoes")
public class DoacaoController {

    @Autowired private DoacaoRepository repository;
    @Autowired private OngRepository ongRepository;
    @Autowired private AuditLogRepository auditLogRepository;
    @Autowired private DoacaoStatusHistoryRepository statusHistoryRepository;
    @Autowired private AdminCheck adminCheck;

    // Apenas admin lista todas
    @GetMapping
    public List<Doacao> listar(@RequestHeader("adminEmail") String email,
                               @RequestHeader("adminSenha") String senha) {
        adminCheck.verificar(email, senha);
        return repository.findAll();
    }

    // Admin lista doações por ONG
    @GetMapping("/ong/{ongId}")
    public List<Doacao> listarPorOng(@PathVariable Long ongId,
                                     @RequestHeader("adminEmail") String email,
                                     @RequestHeader("adminSenha") String senha) {
        adminCheck.verificar(email, senha);
        return repository.findByOngId(ongId);
    }

    // Admin lista logs de auditoria
    @GetMapping("/auditoria")
    public List<AuditLog> auditoria(
            @RequestHeader("adminEmail") String email,
            @RequestHeader("adminSenha") String senha) {
        adminCheck.verificar(email, senha);
        return auditLogRepository.findAll();
    }

    @GetMapping("/{id}")
    public Doacao buscar(@PathVariable Long id,
                         @RequestHeader("usuarioId") Long solicitanteId,
                         @RequestHeader(value = "adminEmail", required = false) String adminEmail,
                         @RequestHeader(value = "adminSenha", required = false) String adminSenha) {
        Doacao doacao = repository.findById(id).orElseThrow();
        if (!doacao.getUsuarioId().equals(solicitanteId)) {
            adminCheck.verificar(adminEmail, adminSenha);
        }
        return doacao;
    }

    @GetMapping("/usuario/{usuarioId}")
    public List<Doacao> listarPorUsuario(@PathVariable Long usuarioId,
                                         @RequestHeader("usuarioId") Long solicitanteId) {
        if (!usuarioId.equals(solicitanteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
        }
        return repository.findByUsuarioId(usuarioId);
    }

    @GetMapping("/historico/{id}")
    public List<DoacaoStatusHistory> historico(@PathVariable Long id,
                                               @RequestHeader("usuarioId") Long solicitanteId,
                                               @RequestHeader(value = "adminEmail", required = false) String adminEmail,
                                               @RequestHeader(value = "adminSenha", required = false) String adminSenha) {
        Doacao doacao = repository.findById(id).orElseThrow();
        if (!doacao.getUsuarioId().equals(solicitanteId)) {
            adminCheck.verificar(adminEmail, adminSenha);
        }
        return statusHistoryRepository.findByDoacaoIdOrderByDataHoraDesc(id);
    }

    @PostMapping
    public Doacao criar(@RequestBody DoacaoDTO dto) {
        Ong ong = ongRepository.findById(dto.getOngId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "ONG não encontrada"));

        // Valida tipos aceitos pela ONG
        if (dto.getItensTipo() != null && ong.getTiposAceitos() != null) {
            List<String> aceitos = Arrays.asList(ong.getTiposAceitos().toLowerCase().split(","));
            List<String> enviados = Arrays.asList(dto.getItensTipo().toLowerCase().split(","));
            for (String item : enviados) {
                if (!aceitos.contains(item.trim())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "A ONG não aceita o tipo de item: " + item.trim());
                }
            }
        }

        Doacao doacao = new Doacao();
        doacao.setNome(dto.getNome());
        doacao.setEmail(dto.getEmail());
        doacao.setOng(ong);
        doacao.setHorario(dto.getHorario());
        doacao.setData(dto.getData());
        doacao.setUsuarioId(dto.getUsuarioId());
        doacao.setItensTipo(dto.getItensTipo());
        doacao.setStatus("AGENDADO");
        Doacao salva = repository.save(doacao);

        auditLogRepository.save(AuditLog.builder()
                .usuarioId(dto.getUsuarioId())
                .acao("CRIAR_DOACAO")
                .detalhe("Doação id=" + salva.getId() + " para ONG " + ong.getNome())
                .build());

        return salva;
    }

    @PutMapping("/{id}")
    public Doacao atualizar(@PathVariable Long id,
                            @RequestHeader("usuarioId") Long usuarioId,
                            @RequestBody DoacaoDTO dto) {
        Doacao doacao = repository.findById(id).orElseThrow();

        if (!doacao.getUsuarioId().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode editar a doação de outro usuário");
        }
        if ("ENTREGUE".equals(doacao.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível editar uma doação já entregue");
        }

        doacao.setNome(dto.getNome());
        doacao.setEmail(dto.getEmail());
        doacao.setHorario(dto.getHorario());
        doacao.setData(dto.getData());

        auditLogRepository.save(AuditLog.builder()
                .usuarioId(usuarioId)
                .acao("EDITAR_DOACAO")
                .detalhe("Doação id=" + id + " editada")
                .build());

        return repository.save(doacao);
    }

    // Apenas admin/ONG confirma entrega
    @PatchMapping("/{id}/confirmar-entrega")
    public Doacao confirmarEntrega(@PathVariable Long id,
                                   @RequestHeader("adminEmail") String email,
                                   @RequestHeader("adminSenha") String senha) {
        adminCheck.verificar(email, senha);
        Doacao doacao = repository.findById(id).orElseThrow();

        if ("ENTREGUE".equals(doacao.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Doação já marcada como entregue");
        }

        String statusAnterior = doacao.getStatus();
        doacao.setStatus("ENTREGUE");
        Doacao salva = repository.save(doacao);

        statusHistoryRepository.save(DoacaoStatusHistory.builder()
                .doacaoId(id)
                .statusAnterior(statusAnterior)
                .statusNovo("ENTREGUE")
                .alteradoPorUsuarioId(-1L) // -1 = admin
                .build());

        auditLogRepository.save(AuditLog.builder()
                .usuarioId(-1L)
                .acao("CONFIRMAR_ENTREGA")
                .detalhe("Doação id=" + id + " confirmada como entregue")
                .build());

        return salva;
    }

    @PatchMapping("/{id}/cancelar")
    public Doacao cancelar(@PathVariable Long id,
                           @RequestHeader("usuarioId") Long usuarioId) {
        Doacao doacao = repository.findById(id).orElseThrow();

        if (!doacao.getUsuarioId().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado");
        }
        if ("ENTREGUE".equals(doacao.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível cancelar uma doação já entregue");
        }

        String statusAnterior = doacao.getStatus();
        doacao.setStatus("CANCELADO");
        Doacao salva = repository.save(doacao);

        statusHistoryRepository.save(DoacaoStatusHistory.builder()
                .doacaoId(id)
                .statusAnterior(statusAnterior)
                .statusNovo("CANCELADO")
                .alteradoPorUsuarioId(usuarioId)
                .build());

        auditLogRepository.save(AuditLog.builder()
                .usuarioId(usuarioId)
                .acao("CANCELAR_DOACAO")
                .detalhe("Doação id=" + id + " cancelada pelo usuário")
                .build());

        return salva;
    }

    @DeleteMapping("/{id}")
    public void deletar(@PathVariable Long id,
                        @RequestHeader("usuarioId") Long usuarioId) {
        Doacao doacao = repository.findById(id).orElseThrow();
        if (!doacao.getUsuarioId().equals(usuarioId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Você não pode deletar a doação de outro usuário");
        }
        if ("ENTREGUE".equals(doacao.getStatus())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível deletar uma doação já entregue");
        }
        auditLogRepository.save(AuditLog.builder()
                .usuarioId(usuarioId)
                .acao("DELETAR_DOACAO")
                .detalhe("Doação id=" + id + " deletada")
                .build());
        repository.deleteById(id);
    }
}
