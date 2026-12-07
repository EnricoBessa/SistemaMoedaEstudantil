package com.moedaestudantil.service.resgate;

import com.moedaestudantil.model.EstadoResgateTipo;

/** Estado final: a empresa parceira já confirmou a utilização do cupom. Nenhuma transição é permitida a partir daqui. */
public class ConfirmadoState implements EstadoResgate {

    @Override
    public EstadoResgateTipo getTipo() {
        return EstadoResgateTipo.CONFIRMADO;
    }
}
