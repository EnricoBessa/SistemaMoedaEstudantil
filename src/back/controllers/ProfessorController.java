package com.moedaestudantil.controller;

import com.moedaestudantil.model.Professor;
import com.moedaestudantil.repository.ProfessorRepository;
import com.moedaestudantil.service.UploadService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/professores")
@CrossOrigin(origins = "*")
public class ProfessorController {

    @Autowired
    private ProfessorRepository professorRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UploadService uploadService;

    // Professores já são pré-cadastrados pela instituição parceira (endpoint exige autenticação).
    @PostMapping
    public ResponseEntity<?> cadastrar(@Valid @RequestBody Professor professor) {
        if (professorRepository.existsById(professor.getCpf())) {
            return ResponseEntity.badRequest().body("Já existe um professor cadastrado com este CPF.");
        }
        if (professor.getSaldoMoedas() <= 0) {
            professor.setSaldoMoedas(1000);
        }
        professor.setSenha(passwordEncoder.encode(professor.getSenha()));
        return ResponseEntity.ok(professorRepository.save(professor));
    }

    @GetMapping
    public List<Professor> listar() {
        return professorRepository.findAll();
    }

    @GetMapping("/{cpf}")
    public ResponseEntity<Professor> buscar(@PathVariable String cpf) {
        return professorRepository.findById(cpf)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{cpf}")
    public ResponseEntity<?> atualizar(@PathVariable String cpf, @Valid @RequestBody Professor dadosNovos) {
        return professorRepository.findById(cpf)
                .map(professor -> {
                    professor.setNome(dadosNovos.getNome());
                    professor.setEmail(dadosNovos.getEmail());
                    return ResponseEntity.ok(professorRepository.save(professor));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{cpf}/avatar")
    public ResponseEntity<?> uploadAvatar(@PathVariable String cpf, @RequestParam("arquivo") MultipartFile arquivo) {
        Professor professor = professorRepository.findById(cpf).orElse(null);
        if (professor == null) {
            return ResponseEntity.notFound().build();
        }
        try {
            professor.setFotoPerfil(uploadService.salvarAvatar(arquivo));
        } catch (UploadService.ArquivoInvalidoException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
        professor.setSenha(null);
        return ResponseEntity.ok(professorRepository.save(professor));
    }
}
