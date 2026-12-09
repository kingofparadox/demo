package com.example.demo.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.UserModel;

public interface UserRepo extends JpaRepository<UserModel, Long> {
    
    UserModel findByCorreo (String correo);
    
    List<UserModel> finfindAll ();


    
}
