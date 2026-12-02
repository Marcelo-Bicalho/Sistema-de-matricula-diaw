package br.pucminas.matriculauni.config;

import br.pucminas.matriculauni.model.*;
import br.pucminas.matriculauni.repository.*;
import br.pucminas.matriculauni.service.PeriodoMatriculaService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Popula o banco com dados de demonstração na primeira execução (banco vazio). */
@Component
public class DataSeeder implements CommandLineRunner {

    private final boolean habilitado;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final CurriculoRepository curriculoRepository;
    private final PeriodoMatriculaRepository periodoRepository;
    private final PeriodoMatriculaService periodoService;
    private final PasswordEncoder encoder;

    public DataSeeder(@Value("${app.seed.enabled}") boolean habilitado, UsuarioRepository usuarioRepository,
                      CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
                      CurriculoRepository curriculoRepository, PeriodoMatriculaRepository periodoRepository,
                      PeriodoMatriculaService periodoService, PasswordEncoder encoder) {
        this.habilitado = habilitado;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.curriculoRepository = curriculoRepository;
        this.periodoRepository = periodoRepository;
        this.periodoService = periodoService;
        this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (!habilitado || usuarioRepository.count() > 0) return;

        Secretaria sec = new Secretaria();
        sec.setNome("Secretaria Acadêmica"); sec.setLogin("secretaria"); sec.setSenhaHash(encoder.encode("secretaria123"));
        sec.setSetor("Secretaria Geral");
        usuarioRepository.save(sec);

        Professor p1 = professor("Prof. Ana Souza", "professor1", "Computação");
        Professor p2 = professor("Prof. Carlos Lima", "professor2", "Matemática");

        Curso curso = new Curso();
        curso.setNome("Engenharia de Software"); curso.setCreditos(240);
        curso = cursoRepository.save(curso);

        List<Disciplina> ds = new ArrayList<>();
        ds.add(disciplina("ESW101", "Algoritmos e Estruturas de Dados", 4, p1));
        ds.add(disciplina("ESW102", "Programação Orientada a Objetos", 4, p1));
        ds.add(disciplina("ESW103", "Banco de Dados", 4, p1));
        ds.add(disciplina("ESW104", "Engenharia de Requisitos", 4, p1));
        ds.add(disciplina("MAT101", "Cálculo I", 4, p2));
        ds.add(disciplina("MAT102", "Matemática Discreta", 4, p2));
        ds.add(disciplina("OPT201", "Computação Gráfica", 2, p1));
        ds.add(disciplina("OPT202", "Tópicos em Inteligência Artificial", 2, p2));
        List<String> ids = ds.stream().map(Disciplina::getId).toList();

        curso.setDisciplinaIds(new ArrayList<>(ids));
        cursoRepository.save(curso);

        for (int i = 1; i <= 3; i++) {
            Aluno a = new Aluno();
            a.setNome("Aluno " + i); a.setLogin("aluno" + i); a.setSenhaHash(encoder.encode("aluno123"));
            a.setNumeroMatricula("2026" + String.format("%04d", i)); a.setCursoId(curso.getId());
            usuarioRepository.save(a);
        }

        String semestre = LocalDate.now().getYear() + "/" + (LocalDate.now().getMonthValue() <= 6 ? 1 : 2);
        Curriculo cur = new Curriculo();
        cur.setSemestre(semestre); cur.setCursoId(curso.getId()); cur.setDisciplinaIds(new ArrayList<>(ids));
        curriculoRepository.save(cur);

        PeriodoMatricula per = new PeriodoMatricula();
        per.setSemestre(semestre);
        per.setDataInicio(LocalDate.now().minusDays(1));
        per.setDataFim(LocalDate.now().plusDays(30));
        per = periodoRepository.save(per);
        periodoService.abrir(per.getId());

        System.out.println(">>> Dados de demonstração criados. Logins: secretaria/secretaria123, "
                + "professor1/prof123, aluno1/aluno123 (aluno1..aluno3)");
    }

    private Professor professor(String nome, String login, String depto) {
        Professor p = new Professor();
        p.setNome(nome); p.setLogin(login); p.setSenhaHash(encoder.encode("prof123")); p.setDepartamento(depto);
        return usuarioRepository.save(p);
    }

    private Disciplina disciplina(String codigo, String nome, int creditos, Professor prof) {
        Disciplina d = new Disciplina();
        d.setCodigo(codigo); d.setNome(nome); d.setCreditos(creditos); d.setProfessorId(prof.getId());
        return disciplinaRepository.save(d);
    }
}
