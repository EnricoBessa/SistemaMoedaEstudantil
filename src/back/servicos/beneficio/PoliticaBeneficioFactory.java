package com.moedaestudantil.service.beneficio;

import com.moedaestudantil.model.TipoPoliticaBeneficio;

import java.util.EnumMap;
import java.util.Map;

/**
 * Resolve o {@link TipoPoliticaBeneficio} cadastrado na Vantagem para a
 * estratégia de cálculo correspondente. Uma nova política entra apenas aqui
 * e numa nova classe, sem alterar o fluxo de resgate em TransacaoService.
 */
public final class PoliticaBeneficioFactory {

    private static final Map<TipoPoliticaBeneficio, PoliticaBeneficio> POLITICAS = new EnumMap<>(TipoPoliticaBeneficio.class);

    static {
        registrar(new DescontoPercentualPolicy());
        registrar(new DescontoFixoPolicy());
        registrar(new BeneficioProgressivoPolicy());
        registrar(new BeneficioMetaMoedasPolicy());
    }

    private PoliticaBeneficioFactory() {}

    private static void registrar(PoliticaBeneficio politica) {
        POLITICAS.put(politica.getTipo(), politica);
    }

    public static PoliticaBeneficio from(TipoPoliticaBeneficio tipo) {
        PoliticaBeneficio politica = POLITICAS.get(tipo);
        if (politica == null) {
            throw new IllegalArgumentException("Política de benefício desconhecida: " + tipo);
        }
        return politica;
    }
}
