package dev.nando.miniagendamento.service;

import dev.nando.miniagendamento.dto.AgendamentoCreateRequest;
import dev.nando.miniagendamento.dto.AgendamentoResponse;
import dev.nando.miniagendamento.dto.AgendamentoUpdateRequest;
import dev.nando.miniagendamento.mapper.AgendamentoMapper;
import dev.nando.miniagendamento.model.Agendamento;
import dev.nando.miniagendamento.model.StatusAgendamento;
import dev.nando.miniagendamento.repository.AgendamentoRepository;
import dev.nando.miniagendamento.validator.CriarAgendamentoValidator;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.stereotype.Service;

import static dev.nando.miniagendamento.mapper.AgendamentoMapper.*;
import static dev.nando.miniagendamento.mapper.AgendamentoMapper.merge;
import static dev.nando.miniagendamento.mapper.AgendamentoMapper.toResponse;

@Service
public class AgendamentoService {

    public final AgendamentoRepository agendamentoRepository;
    public final CriarAgendamentoValidator criarAgendamentoValidator;

    public AgendamentoService(AgendamentoRepository agendamentoRepository, CriarAgendamentoValidator criarAgendamentoValidator) {
        this.agendamentoRepository = agendamentoRepository;
        this.criarAgendamentoValidator = criarAgendamentoValidator;
    }

    @Transactional
    public AgendamentoResponse criar(@Valid AgendamentoCreateRequest req) {

        criarAgendamentoValidator.validarIntervalor(req.dataInicio(), req.dataFim());
        criarAgendamentoValidator.checarConflito(req.usuario(), req.dataInicio(), req.dataFim(), null);

        Agendamento entity = toEntity(req);
        entity = agendamentoRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional
    public AgendamentoResponse atualizar(Long id, @Valid AgendamentoUpdateRequest req) {
        Agendamento entity = agendamentoRepository.findById(id)
                        .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));
        merge(entity, req);

        criarAgendamentoValidator.validarIntervalor(req.dataInicio(), req.dataFim());
        criarAgendamentoValidator.checarConflito(entity.getUsuario(), req.dataInicio(), req.dataFim(), null);

        entity = agendamentoRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional
    public AgendamentoResponse cancelar(Long id) {
        Agendamento entity = agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));

        entity.setStatus(StatusAgendamento.CANCELADO);

        entity = agendamentoRepository.save(entity);
        return toResponse(entity);
    }

    @Transactional
    public AgendamentoResponse concluir(Long id) {
        Agendamento entity = agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));

        entity.setStatus(StatusAgendamento.CONCLUIDO);

        entity = agendamentoRepository.save(entity);
        return toResponse(entity);
    }

    public AgendamentoResponse buscarPorId(Long id) {
        Agendamento entity = agendamentoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Agendamento não encontrado"));

        return toResponse(entity);
    }
}
