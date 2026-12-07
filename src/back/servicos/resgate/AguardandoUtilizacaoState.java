package com.moedaestudantil.service.resgate;

import com.moedaestudantil.model.EstadoResgateTipo;
import com.moedaestudantil.model.Transacao;

/** Cupom já foi gerado e enviado ao aluno; aguarda confirmação da empresa parceira, cancelamento ou expiração do prazo. */
public class AguardandoUtilizacaoState implements EstadoResgate {

    @Override
    public EstadoResgateTipo getTipo() {
        return EstadoResgateTipo.AGUARDANDO_UTILIZACAO;
    }

    @Override
    public void confirmar(Transacao transacao) {
        transacao.setEstado(EstadoResgateTipo.CONFIRMADO);
    }

    @Override
    public void cancelar(Transacao transacao) {
        transacao.setEstado(EstadoResgateTipo.CANCELADO);
    }

    @Override
    public void expirar(Transacao transacao) {
        transacao.setEstado(EstadoResgateTipo.EXPIRADO);
    }
}
