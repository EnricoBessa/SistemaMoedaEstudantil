package com.moedaestudantil.service.beneficio;

import com.moedaestudantil.model.Aluno;
import com.moedaestudantil.model.TipoPoliticaBeneficio;
import com.moedaestudantil.model.Vantagem;

/** Desconto percentual fixo sobre o valor de uma vantagem (ex.: 20% de desconto). */
public class DescontoPercentualPolicy implements PoliticaBeneficio {

    @Override
    public TipoPoliticaBeneficio getTipo() {
        return TipoPoliticaBeneficio.DESCONTO_PERCENTUAL;
    }

    @Override
    public int calcularCustoFinal(Aluno aluno, Vantagem vantagem, int totalMoedasRecebidas) {
        int percentual = vantagem.getValorPolitica();
        int desconto = (vantagem.getCustoMoedas() * percentual) / 100;
        return Math.max(0, vantagem.getCustoMoedas() - desconto);
    }
}
