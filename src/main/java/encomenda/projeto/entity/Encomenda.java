package encomenda.projeto.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Encomenda {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false)
  private String descricao;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private StatusEncomenda statusEncomenda;

  @Column(nullable = false)
  private LocalDateTime dataEncomenda;

  private LocalDateTime dataEntrega;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "id_cliente", nullable = false)
  private Usuario cliente;

  @OneToMany(mappedBy = "encomenda", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<ItemEncomenda> itensEncomenda = new ArrayList<>();
}
