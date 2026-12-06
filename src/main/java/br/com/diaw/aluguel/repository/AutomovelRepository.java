package br.com.diaw.aluguel.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import br.com.diaw.aluguel.model.Automovel;

public interface AutomovelRepository extends MongoRepository<Automovel, String> {

    Optional<Automovel> findByPlaca(String placa);

    Optional<Automovel> findByMatricula(String matricula);

    boolean existsByProprietarioId(String proprietarioId);
}
