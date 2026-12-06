package br.com.diaw.aluguel.repository;

import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.repository.MongoRepository;
import br.com.diaw.aluguel.model.PedidoAluguel;
import br.com.diaw.aluguel.model.StatusPedido;

public interface PedidoRepository extends MongoRepository<PedidoAluguel, String> {

    List<PedidoAluguel> findByClienteId(String clienteId, Sort sort);

    List<PedidoAluguel> findByStatus(StatusPedido status, Sort sort);

    boolean existsByAutomovelIdAndStatusIn(String automovelId, Collection<StatusPedido> status);

    boolean existsByClienteIdAndStatusIn(String clienteId, Collection<StatusPedido> status);

    void deleteByClienteId(String clienteId);
}
