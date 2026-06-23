package com.itb.inf3bn.givenet.model.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "doacao")
@Setter
@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(length = 100, nullable = false)
    private String nome;

    @Column(length = 150, nullable = false)
    private String email;

    @Column(length = 10, nullable = false)
    private String horario;

    @Column(length = 50, nullable = true)
    private String data;

    @Column(nullable = false)
    private Long usuarioId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "ong_id", nullable = false)
    private Ong ong;

    // ex: "roupa,alimento"
    @Column(length = 255, nullable = true)
    private String itensTipo;

    @Column(length = 20, nullable = false)
    @Builder.Default
    private String status = "AGENDADO"; // AGENDADO | ENTREGUE | CANCELADO
}
