package com.moedaestudantil.service.beneficio;

import com.moedaestudantil.model.Aluno;
import com.moedaestudantil.model.TipoPoliticaBeneficio;
import com.moedaestudantil.model.Vantagem;

/** Benefício especial para alunos que atingirem determinada quantidade de moedas recebidas de professores. */
public class BeneficioMetaMoedasPolicy implements PoliticaBeneficio {

    @Override
    public TipoPoliticaBeneficio getTipo() {
        return TipoPoliticaBeneficio.META_MOEDAS_RECEBIDAS;
    }

    @Override
    public int calcularCustoFinal(Aluno aluno, Vantagem vantagem, int totalMoedasRecebidas) {
        if (totalMoedasRecebidas < vantagem.getLimitePolitica()) {
            return vantagem.getCustoMoedas();
        }
        int desconto = (vantagem.getCustoMoedas() * vantagem.getValorPolitica()) / 100;
        return Math.max(0, vantagem.getCustoMoedas() - desconto);
    }
}
