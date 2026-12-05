package br.com.diaw.aluguel.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.data.mongodb.repository.Query;
import br.com.diaw.aluguel.model.Cliente;

public interface ClienteRepository extends MongoRepository<Cliente, String> {

    Optional<Cliente> findByCpf(String cpf);

    @Query("{ '_class': 'Cliente' }")
    List<Cliente> listarTodos(Sort sort);
}
