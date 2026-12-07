package com.moedaestudantil.repository;

import com.moedaestudantil.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    List<Transacao> findByAlunoCpfOrderByDataDesc(String alunoCpf);
    List<Transacao> findByProfessorCpfOrderByDataDesc(String professorCpf);
    List<Transacao> findByVantagemEmpresaParceiraCnpjOrderByDataDesc(String empresaCnpj);

    // Soma de todas as moedas já recebidas pelo aluno de professores; usada pela política de benefício por meta.
    @Query("SELECT COALESCE(SUM(t.quantidade), 0) FROM Transacao t WHERE t.aluno.cpf = :alunoCpf AND t.professor IS NOT NULL")
    int totalMoedasRecebidas(@Param("alunoCpf") String alunoCpf);
}
