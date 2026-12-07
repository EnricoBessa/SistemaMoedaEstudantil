package com.moedaestudantil.service.resgate;

import com.moedaestudantil.model.EstadoResgateTipo;
import com.moedaestudantil.model.Transacao;

/** Resgate acabou de ser solicitado pelo aluno; ainda sem cupom gerado. */
public class SolicitadoState implements EstadoResgate {

    @Override
    public EstadoResgateTipo getTipo() {
        return EstadoResgateTipo.SOLICITADO;
    }

    @Override
    public void cancelar(Transacao transacao) {
        transacao.setEstado(EstadoResgateTipo.CANCELADO);
    }

    @Override
    public void cupomGerado(Transacao transacao) {
        transacao.setEstado(EstadoResgateTipo.AGUARDANDO_UTILIZACAO);
    }
}
