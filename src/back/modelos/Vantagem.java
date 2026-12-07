package com.moedaestudantil.model;

import jakarta.persistence.*;

@Entity
@Table(name = "tb_vantagem")
public class Vantagem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String descricao;
    private String foto;
    private int custoMoedas;

    @Enumerated(EnumType.STRING)
    private TipoPoliticaBeneficio tipoPolitica;

    // Percentual (0-100) para políticas de desconto percentual/progressivo, ou quantidade fixa de moedas para desconto fixo.
    private int valorPolitica;

    // Limite de saldo (PROGRESSIVO_POR_SALDO) ou de moedas recebidas (META_MOEDAS_RECEBIDAS) necessário para o benefício se aplicar.
    private int limitePolitica;

    @ManyToOne
    @JoinColumn(name = "empresa_cnpj")
    private EmpresaParceira empresaParceira;

    public Vantagem() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = foto; }
    public int getCustoMoedas() { return custoMoedas; }
    public void setCustoMoedas(int custoMoedas) { this.custoMoedas = custoMoedas; }
    public TipoPoliticaBeneficio getTipoPolitica() { return tipoPolitica; }
    public void setTipoPolitica(TipoPoliticaBeneficio tipoPolitica) { this.tipoPolitica = tipoPolitica; }
    public int getValorPolitica() { return valorPolitica; }
    public void setValorPolitica(int valorPolitica) { this.valorPolitica = valorPolitica; }
    public int getLimitePolitica() { return limitePolitica; }
    public void setLimitePolitica(int limitePolitica) { this.limitePolitica = limitePolitica; }
    public EmpresaParceira getEmpresaParceira() { return empresaParceira; }
    public void setEmpresaParceira(EmpresaParceira empresaParceira) { this.empresaParceira = empresaParceira; }
}
