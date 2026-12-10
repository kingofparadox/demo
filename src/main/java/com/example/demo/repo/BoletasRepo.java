package com.example.demo.repo;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.BoletasModel;
import com.example.demo.model.UserModel;

public interface BoletasRepo extends JpaRepository<BoletasModel,Long> {
    BoletasModel findByIdBoleta(Long idBoleta); // o usa findById(id) si no tienes campo idBoleta
    List<BoletasModel> findByUser(UserModel user);
    List<BoletasModel> findByEstado(String estado);
    List<BoletasModel> findByEstadoAndFechaEmisionBetweenOrderByTotalDesc(
        String estado,
        LocalDateTime fechaInicio,
        LocalDateTime fechaFin
);
}
