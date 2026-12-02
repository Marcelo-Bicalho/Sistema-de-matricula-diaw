package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.UsuarioRequest;
import br.pucminas.matriculauni.dto.Dtos.UsuarioResponse;
import br.pucminas.matriculauni.exception.RecursoNaoEncontradoException;
import br.pucminas.matriculauni.exception.RegraNegocioException;
import br.pucminas.matriculauni.model.Aluno;
import br.pucminas.matriculauni.model.Professor;
import br.pucminas.matriculauni.model.StatusMatricula;
import br.pucminas.matriculauni.model.Usuario;
import br.pucminas.matriculauni.repository.AlunoRepository;
import br.pucminas.matriculauni.repository.CursoRepository;
import br.pucminas.matriculauni.repository.DisciplinaRepository;
import br.pucminas.matriculauni.repository.MatriculaRepository;
import br.pucminas.matriculauni.repository.ProfessorRepository;
import br.pucminas.matriculauni.repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

/** Cadastro de alunos e professores (secretaria). Cria também as credenciais de acesso. */
@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final AlunoRepository alunoRepository;
    private final ProfessorRepository professorRepository;
    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final MatriculaRepository matriculaRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, AlunoRepository alunoRepository,
                          ProfessorRepository professorRepository, CursoRepository cursoRepository,
                          DisciplinaRepository disciplinaRepository, MatriculaRepository matriculaRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.alunoRepository = alunoRepository;
        this.professorRepository = professorRepository;
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.matriculaRepository = matriculaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // ---------- alunos ----------
    public List<UsuarioResponse> listarAlunos() {
        return alunoRepository.findAll().stream().map(this::paraResposta).toList();
    }

    public UsuarioResponse criarAluno(UsuarioRequest r) {
        exigirSenha(r);
        exigirLoginLivre(r.login());
        return salvarAluno(new Aluno(), r);
    }

    public UsuarioResponse atualizarAluno(String id, UsuarioRequest r) {
        Aluno a = alunoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
        if (!a.getLogin().equals(r.login())) exigirLoginLivre(r.login());
        return salvarAluno(a, r);
    }

    public void removerAluno(String id) {
        Aluno a = alunoRepository.findById(id).orElseThrow(() -> new RecursoNaoEncontradoException("Aluno não encontrado"));
        if (matriculaRepository.existsByAlunoIdAndStatus(id, StatusMatricula.ATIVA)) {
            throw new RegraNegocioException("Não é possível remover aluno com matrículas ativas");
        }
        alunoRepository.delete(a);
    }

    private UsuarioResponse salvarAluno(Aluno a, UsuarioRequest r) {
        if (r.cursoId() == null || !cursoRepository.existsById(r.cursoId())) {
            throw new RegraNegocioException("Informe um curso válido para o aluno");
        }
        if (r.numeroMatricula() == null || r.numeroMatricula().isBlank()) {
            throw new RegraNegocioException("Informe o número de matrícula do aluno");
        }
        boolean mudouNumero = a.getNumeroMatricula() == null || !a.getNumeroMatricula().equals(r.numeroMatricula());
        if (mudouNumero && alunoRepository.existsByNumeroMatricula(r.numeroMatricula())) {
            throw new RegraNegocioException("Número de matrícula já cadastrado");
        }
        preencherBase(a, r);
        a.setNumeroMatricula(r.numeroMatricula());
        a.setCursoId(r.cursoId());
        return paraResposta(alunoRepository.save(a));
    }

    // ---------- professores ----------
    public List<UsuarioResponse> listarProfessores() {
        return professorRepository.findAll().stream().map(this::paraResposta).toList();
    }

    public UsuarioResponse criarProfessor(UsuarioRequest r) {
        exigirSenha(r);
        exigirLoginLivre(r.login());
        return salvarProfessor(new Professor(), r);
    }

    public UsuarioResponse atualizarProfessor(String id, UsuarioRequest r) {
        Professor p = professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
        if (!p.getLogin().equals(r.login())) exigirLoginLivre(r.login());
        return salvarProfessor(p, r);
    }

    public void removerProfessor(String id) {
        Professor p = professorRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Professor não encontrado"));
        if (disciplinaRepository.existsByProfessorId(id)) {
            throw new RegraNegocioException("Professor possui disciplinas vinculadas");
        }
        professorRepository.delete(p);
    }

    private UsuarioResponse salvarProfessor(Professor p, UsuarioRequest r) {
        preencherBase(p, r);
        p.setDepartamento(r.departamento());
        return paraResposta(professorRepository.save(p));
    }

    // ---------- util ----------
    private void preencherBase(Usuario u, UsuarioRequest r) {
        u.setNome(r.nome());
        u.setLogin(r.login());
        if (r.senha() != null && !r.senha().isBlank()) {
            u.setSenhaHash(passwordEncoder.encode(r.senha()));
        }
    }

    private void exigirSenha(UsuarioRequest r) {
        if (r.senha() == null || r.senha().isBlank()) {
            throw new RegraNegocioException("A senha inicial é obrigatória");
        }
    }

    private void exigirLoginLivre(String login) {
        if (usuarioRepository.existsByLogin(login)) {
            throw new RegraNegocioException("Login já utilizado");
        }
    }

    private UsuarioResponse paraResposta(Usuario u) {
        String numero = null, cursoId = null, depto = null;
        if (u instanceof Aluno a) { numero = a.getNumeroMatricula(); cursoId = a.getCursoId(); }
        if (u instanceof Professor p) { depto = p.getDepartamento(); }
        return new UsuarioResponse(u.getId(), u.getNome(), u.getLogin(), u.getPerfil(), numero, cursoId, depto);
    }
}
