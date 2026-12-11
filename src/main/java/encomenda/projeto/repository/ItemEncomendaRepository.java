package encomenda.projeto.repository;

import encomenda.projeto.entity.ItemEncomenda;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemEncomendaRepository extends JpaRepository<ItemEncomenda, Long> {
  boolean existsByProduto_Id(Long produtoId);
}
