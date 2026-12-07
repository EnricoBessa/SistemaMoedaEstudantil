package com.moedaestudantil.service.resgate;

import com.moedaestudantil.model.EstadoResgateTipo;

import java.util.EnumMap;
import java.util.Map;

/**
 * Resolve o {@link EstadoResgateTipo} persistido na Transacao para a instância
 * de comportamento (State) correspondente. É o único ponto da aplicação que
 * conhece a lista completa de estados — novas situações entram aqui, sem
 * tocar em TransacaoService.
 */
public final class EstadoResgateFactory {

    private static final Map<EstadoResgateTipo, EstadoResgate> ESTADOS = new EnumMap<>(EstadoResgateTipo.class);

    static {
        registrar(new SolicitadoState());
        registrar(new AguardandoUtilizacaoState());
        registrar(new ConfirmadoState());
        registrar(new CanceladoState());
        registrar(new ExpiradoState());
    }

    private EstadoResgateFactory() {}

    private static void registrar(EstadoResgate estado) {
        ESTADOS.put(estado.getTipo(), estado);
    }

    public static EstadoResgate from(EstadoResgateTipo tipo) {
        EstadoResgate estado = ESTADOS.get(tipo);
        if (estado == null) {
            throw new IllegalArgumentException("Estado de resgate desconhecido: " + tipo);
        }
        return estado;
    }
}
