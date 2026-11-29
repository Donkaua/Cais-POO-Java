package br.edu.recife.cais.repository;

import br.edu.recife.cais.domain.Usuario;
import br.edu.recife.cais.domain.enums.TipoConta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);

    List<Usuario> findByTipoConta(TipoConta tipoConta);
}
