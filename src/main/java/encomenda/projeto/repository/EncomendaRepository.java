package encomenda.projeto.repository;

import encomenda.projeto.entity.Encomenda;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EncomendaRepository extends JpaRepository<Encomenda, Long> {
  List<Encomenda> findAllByCliente_Id(Long clienteId);
}
