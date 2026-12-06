package br.com.diaw.aluguel.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import br.com.diaw.aluguel.model.Usuario;

public interface UsuarioRepository extends MongoRepository<Usuario, String> {
    Optional<Usuario> findByEmail(String email);

    @Query("{ 'cnpj': ?0 }")
    Optional<Usuario> buscarPorCnpj(String cnpj);

    @Query("{ '_class': { $in: ['Banco', 'Empresa'] } }")
    List<Usuario> listarAgentes(Sort sort);
}
