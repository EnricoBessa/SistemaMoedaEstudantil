package com.moedaestudantil.service;

import com.moedaestudantil.event.MoedaRecebidaEvent;
import com.moedaestudantil.event.VantagemResgatadaEvent;
import com.moedaestudantil.model.*;
import com.moedaestudantil.repository.*;
import com.moedaestudantil.service.beneficio.PoliticaBeneficio;
import com.moedaestudantil.service.beneficio.PoliticaBeneficioFactory;
import com.moedaestudantil.service.resgate.EstadoResgate;
import com.moedaestudantil.service.resgate.EstadoResgateFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;
    private final VantagemRepository vantagemRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TransacaoService(TransacaoRepository transacaoRepository,
                             ProfessorRepository professorRepository,
                             AlunoRepository alunoRepository,
                             VantagemRepository vantagemRepository,
                             ApplicationEventPublisher eventPublisher) {
        this.transacaoRepository = transacaoRepository;
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
        this.vantagemRepository = vantagemRepository;
        this.eventPublisher = eventPublisher;
    }

    public static class SaldoInsuficienteException extends RuntimeException {
        public SaldoInsuficienteException(String mensagem) { super(mensagem); }
    }

    public static class DadosInvalidosException extends RuntimeException {
        public DadosInvalidosException(String mensagem) { super(mensagem); }
    }

    public Transacao enviarMoedas(String professorCpf, String alunoCpf, int quantidade, String motivo) {
        Professor professor = professorRepository.findById(professorCpf)
                .orElseThrow(() -> new RuntimeException("Professor não encontrado!"));

        Aluno aluno = alunoRepository.findById(alunoCpf)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado!"));

        if (quantidade <= 0) {
            throw new DadosInvalidosException("Erro: a quantidade de moedas deve ser maior que zero!");
        }
        if (motivo == null || motivo.isBlank()) {
            throw new DadosInvalidosException("Erro: o motivo do reconhecimento é obrigatório!");
        }
        if (professor.getSaldoMoedas() < quantidade) {
            throw new SaldoInsuficienteException("Erro: Saldo insuficiente de moedas!");
        }

        professor.setSaldoMoedas(professor.getSaldoMoedas() - quantidade);
        aluno.setSaldoMoedas(aluno.getSaldoMoedas() + quantidade);
        professorRepository.save(professor);
        alunoRepository.save(aluno);

        Transacao transacao = new Transacao();
        transacao.setProfessor(professor);
        transacao.setAluno(aluno);
        transacao.setQuantidade(quantidade);
        transacao.setMotivo(motivo);
        transacao = transacaoRepository.save(transacao);

        eventPublisher.publishEvent(new MoedaRecebidaEvent(aluno, professor, quantidade, motivo));

        return transacao;
    }

    public Transacao resgatarVantagem(String alunoCpf, Long vantagemId) {
        Aluno aluno = alunoRepository.findById(alunoCpf)
                .orElseThrow(() -> new RuntimeException("Aluno não encontrado!"));

        Vantagem vantagem = vantagemRepository.findById(vantagemId)
                .orElseThrow(() -> new RuntimeException("Vantagem não encontrada!"));

        int custoFinal = calcularCustoFinal(aluno, vantagem);

        if (aluno.getSaldoMoedas() < custoFinal) {
            throw new SaldoInsuficienteException("Erro: Saldo insuficiente para resgatar esta vantagem!");
        }

        aluno.setSaldoMoedas(aluno.getSaldoMoedas() - custoFinal);
        alunoRepository.save(aluno);

        Transacao transacao = new Transacao();
        transacao.setAluno(aluno);
        transacao.setVantagem(vantagem);
        transacao.setQuantidade(custoFinal);
        transacao.setMotivo("Resgate de vantagem: " + vantagem.getDescricao());
        transacao.setEstado(EstadoResgateTipo.SOLICITADO);

        String codigoCupom = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        transacao.setCodigoCupom(codigoCupom);
        estadoAtual(transacao).cupomGerado(transacao);

        transacao = transacaoRepository.save(transacao);

        eventPublisher.publishEvent(new VantagemResgatadaEvent(aluno, vantagem, codigoCupom));

        return transacao;
    }

    /** Strategy: delega o cálculo do custo final à política de benefício cadastrada na vantagem. */
    private int calcularCustoFinal(Aluno aluno, Vantagem vantagem) {
        if (vantagem.getTipoPolitica() == null) {
            return vantagem.getCustoMoedas();
        }
        PoliticaBeneficio politica = PoliticaBeneficioFactory.from(vantagem.getTipoPolitica());
        int totalMoedasRecebidas = transacaoRepository.totalMoedasRecebidas(aluno.getCpf());
        return politica.calcularCustoFinal(aluno, vantagem, totalMoedasRecebidas);
    }

    /** Empresa parceira confirma a utilização do cupom pelo aluno (State: AGUARDANDO_UTILIZACAO -> CONFIRMADO). */
    public Transacao confirmarResgate(Long transacaoId) {
        Transacao transacao = buscarResgate(transacaoId);
        estadoAtual(transacao).confirmar(transacao);
        return transacaoRepository.save(transacao);
    }

    /** Cancelamento do resgate pelo aluno ou pela administração (State: SOLICITADO/AGUARDANDO_UTILIZACAO -> CANCELADO). */
    public Transacao cancelarResgate(Long transacaoId) {
        Transacao transacao = buscarResgate(transacaoId);
        estadoAtual(transacao).cancelar(transacao);
        return transacaoRepository.save(transacao);
    }

    /** Expiração automática do prazo de utilização do cupom (State: AGUARDANDO_UTILIZACAO -> EXPIRADO). */
    public Transacao expirarResgate(Long transacaoId) {
        Transacao transacao = buscarResgate(transacaoId);
        estadoAtual(transacao).expirar(transacao);
        return transacaoRepository.save(transacao);
    }

    private Transacao buscarResgate(Long transacaoId) {
        Transacao transacao = transacaoRepository.findById(transacaoId)
                .orElseThrow(() -> new RuntimeException("Transação não encontrada!"));
        if (transacao.getEstado() == null) {
            throw new DadosInvalidosException("Esta transação não é um resgate de vantagem.");
        }
        return transacao;
    }

    private EstadoResgate estadoAtual(Transacao transacao) {
        return EstadoResgateFactory.from(transacao.getEstado());
    }
}
