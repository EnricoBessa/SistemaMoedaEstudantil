package com.moedaestudantil.service.beneficio;

import com.moedaestudantil.model.Aluno;
import com.moedaestudantil.model.TipoPoliticaBeneficio;
import com.moedaestudantil.model.Vantagem;

/** Benefício progressivo conforme a quantidade de moedas acumuladas (saldo atual) pelo aluno. */
public class BeneficioProgressivoPolicy implements PoliticaBeneficio {

    @Override
    public TipoPoliticaBeneficio getTipo() {
        return TipoPoliticaBeneficio.PROGRESSIVO_POR_SALDO;
    }

    @Override
    public int calcularCustoFinal(Aluno aluno, Vantagem vantagem, int totalMoedasRecebidas) {
        if (aluno.getSaldoMoedas() < vantagem.getLimitePolitica()) {
            return vantagem.getCustoMoedas();
        }
        int desconto = (vantagem.getCustoMoedas() * vantagem.getValorPolitica()) / 100;
        return Math.max(0, vantagem.getCustoMoedas() - desconto);
    }
}
