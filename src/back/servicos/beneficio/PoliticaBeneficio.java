package com.moedaestudantil.service.beneficio;

import com.moedaestudantil.model.Aluno;
import com.moedaestudantil.model.TipoPoliticaBeneficio;
import com.moedaestudantil.model.Vantagem;

/**
 * Strategy (GoF). Cada política de concessão de benefício encapsula sua
 * própria regra de cálculo do custo final do resgate, permitindo que a
 * empresa parceira troque a política de uma Vantagem sem alterar o
 * TransacaoService nem criar condicionais por tipo de benefício.
 */
public interface PoliticaBeneficio {

    TipoPoliticaBeneficio getTipo();

    /**
     * @param totalMoedasRecebidas total histórico de moedas que o aluno já recebeu de professores
     *                             (usado apenas pelas políticas que dependem desse dado).
     */
    int calcularCustoFinal(Aluno aluno, Vantagem vantagem, int totalMoedasRecebidas);
}
