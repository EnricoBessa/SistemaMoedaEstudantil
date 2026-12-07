package com.moedaestudantil.service.resgate;

import com.moedaestudantil.model.EstadoResgateTipo;

/** Estado final: prazo de utilização do cupom terminou sem confirmação. Nenhuma transição é permitida a partir daqui. */
public class ExpiradoState implements EstadoResgate {

    @Override
    public EstadoResgateTipo getTipo() {
        return EstadoResgateTipo.EXPIRADO;
    }
}
