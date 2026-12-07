package com.moedaestudantil.service.beneficio;

import com.moedaestudantil.model.Aluno;
import com.moedaestudantil.model.TipoPoliticaBeneficio;
import com.moedaestudantil.model.Vantagem;

/** Desconto fixo em moedas para determinados produtos (ex.: -50 moedas). */
public class DescontoFixoPolicy implements PoliticaBeneficio {

    @Override
    public TipoPoliticaBeneficio getTipo() {
        return TipoPoliticaBeneficio.DESCONTO_FIXO;
    }

    @Override
    public int calcularCustoFinal(Aluno aluno, Vantagem vantagem, int totalMoedasRecebidas) {
        return Math.max(0, vantagem.getCustoMoedas() - vantagem.getValorPolitica());
    }
}
