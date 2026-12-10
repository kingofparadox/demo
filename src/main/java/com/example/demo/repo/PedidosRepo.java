package com.example.demo.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.BoletasModel;
import com.example.demo.model.PedidosModel;
import com.example.demo.model.UserModel;

public interface PedidosRepo extends JpaRepository<PedidosModel, Long> {

    List<PedidosModel> findByUsuarioOrderByFechaDesc(UserModel usuario);

    List<PedidosModel> findByEntregadoOrderByFechaDesc(boolean entregado);

    List<PedidosModel> findByUsuarioAndEntregadoOrderByFechaDesc(UserModel usuario, boolean entregado);

    PedidosModel findByBoleta(BoletasModel boleta);

    PedidosModel findByBoleta_Id(Long boletaId);

    List<PedidosModel> findByFechaBetweenOrderByFechaDesc(LocalDateTime desde, LocalDateTime hasta);

    List<PedidosModel> findByEntregadoAndFechaEntregaBetweenOrderByFechaEntregaDesc(
            boolean entregado,
            LocalDateTime desde,
            LocalDateTime hasta
    );
}