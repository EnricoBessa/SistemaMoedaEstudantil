package com.moedaestudantil.service.resgate;

import com.moedaestudantil.model.EstadoResgateTipo;

/** Estado final: resgate cancelado. Nenhuma transição é permitida a partir daqui. */
public class CanceladoState implements EstadoResgate {

    @Override
    public EstadoResgateTipo getTipo() {
        return EstadoResgateTipo.CANCELADO;
    }
}
