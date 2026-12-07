package com.moedaestudantil.service.resgate;

import com.moedaestudantil.model.EstadoResgateTipo;
import com.moedaestudantil.model.Transacao;

/**
 * State (GoF). Cada estado do ciclo de vida do resgate sabe decidir, por si só,
 * para quais estados pode transicionar — a TransacaoService não concentra
 * nenhuma condicional de "estado atual x ação solicitada".
 */
public interface EstadoResgate {

    EstadoResgateTipo getTipo();

    default void confirmar(Transacao transacao) {
        throw new TransicaoInvalidaException(getTipo(), "confirmar");
    }

    default void cancelar(Transacao transacao) {
        throw new TransicaoInvalidaException(getTipo(), "cancelar");
    }

    default void expirar(Transacao transacao) {
        throw new TransicaoInvalidaException(getTipo(), "expirar");
    }

    default void cupomGerado(Transacao transacao) {
        throw new TransicaoInvalidaException(getTipo(), "gerar cupom");
    }

    class TransicaoInvalidaException extends RuntimeException {
        public TransicaoInvalidaException(EstadoResgateTipo estadoAtual, String acao) {
            super("Não é possível '" + acao + "' um resgate no estado " + estadoAtual + ".");
        }
    }
}
