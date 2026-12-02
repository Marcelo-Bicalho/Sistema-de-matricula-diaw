package br.pucminas.matriculauni.service;

import br.pucminas.matriculauni.dto.Dtos.LoginResponse;
import br.pucminas.matriculauni.exception.CredenciaisInvalidasException;
import br.pucminas.matriculauni.model.Usuario;
import br.pucminas.matriculauni.repository.UsuarioRepository;
import br.pucminas.matriculauni.security.JwtService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** RN01: valida login e senha e emite o token de acesso. */
    public LoginResponse login(String login, String senha) {
        Usuario usuario = usuarioRepository.findByLogin(login).orElseThrow(CredenciaisInvalidasException::new);
        if (!usuario.autenticar(senha, passwordEncoder)) {
            throw new CredenciaisInvalidasException();
        }
        return new LoginResponse(jwtService.gerar(usuario), usuario.getId(), usuario.getNome(), usuario.getPerfil());
    }
}
