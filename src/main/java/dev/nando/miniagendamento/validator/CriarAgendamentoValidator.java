package dev.nando.miniagendamento.validator;

import dev.nando.miniagendamento.repository.AgendamentoRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class CriarAgendamentoValidator {
    public final AgendamentoRepository agendamentoRepository;

    public CriarAgendamentoValidator(AgendamentoRepository agendamentoRepository) {
        this.agendamentoRepository = agendamentoRepository;
    }

    public void validarIntervalor(LocalDateTime inicio, LocalDateTime fim) {
        if (inicio == null || fim == null || !inicio.isBefore(fim)) {
            throw new IllegalArgumentException("Intervalo inválido: dataInicio deve ser anterior a dataFim");
        }
    }

    public void checarConflito(String usuario, LocalDateTime inicio, LocalDateTime fim, Long id) {
        if (agendamentoRepository.existsConflito(usuario, inicio, fim, id)) {
            throw new IllegalArgumentException("Conflito na agenda: já existe um agendamento nesse período");
        }
    }
}
