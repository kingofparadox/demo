package com.example.demo.service;

import java.util.List;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.error.InvalidCredentialsException;
import com.example.demo.model.RolModel;
import com.example.demo.model.UserModel;
import com.example.demo.repo.RolRepo;
import com.example.demo.repo.UserRepo;
import com.example.demo.shared.sharedUserRol.RolCreateDto;
import com.example.demo.shared.sharedUserRol.UserRolCreateDto;
import com.example.demo.shared.sharedUserRol.UserRolLoginDto;
import com.example.demo.shared.sharedUserRol.UserRolResponseDto;
import com.example.demo.shared.sharedUserRol.UserRolUpdateDto;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UsuariosService {
    
    private  final UserRepo userRepo;
    private  final RolRepo rolRepo;
    private  final PasswordEncoder passwordEncoder;

    @Transactional
    public UserRolResponseDto createUser(UserRolCreateDto dto){
        RolModel rol =rolRepo.findByNombre(dto.rol());
        if(rol != null){
            String ecriptada=passwordEncoder.encode(dto.password());
            return UserRolResponseDto.fromEntity(
                userRepo.save(dto.toEntity(rol, ecriptada))
            );
        }else{
        throw new EmptyResultDataAccessException("rol "+dto.rol()+" no encontrado", 1);
        }
    }
    @Transactional(readOnly = true)
    public List<UserRolResponseDto> listar(){
        return  userRepo.findAll().stream()
            .map(UserRolResponseDto::fromEntity).toList();
    }

    @Transactional(readOnly = true)
    public UserRolResponseDto login (UserRolLoginDto dto){
        UserModel user = userRepo.findByCorreo(dto.correo());
        if (user==null){
            throw new EmptyResultDataAccessException("correo "+dto.correo()+" no registrado", 1);
        }else{
            if(passwordEncoder.matches(dto.password(), user.getPassword())){
                return UserRolResponseDto.fromEntity(user);
            }else{
                throw new InvalidCredentialsException("contraseña incorrecta");
            }
        }
    }
    
    @Transactional
    public UserRolResponseDto actualizarUsuario( UserRolUpdateDto dto) {
        UserModel usuario = userRepo.findByCorreo(dto.correo());
        if (usuario== null){
            throw new EmptyResultDataAccessException("correo "+dto.correo()+" no registrado", 1);
        }
        RolModel nuevoRol = null;
        if (dto.rolNombre() != null && !dto.rolNombre().isBlank()) {
            nuevoRol = rolRepo.findByNombre(dto.rolNombre());
            if(nuevoRol== null){
                throw new EmptyResultDataAccessException("rol "+dto.rolNombre()+" no encontrado", 1);
            }
        }

        String nuevaPassword = (dto.password() != null && !dto.password().isBlank())
                ? passwordEncoder.encode(dto.password())
                : null;

        dto.applyToEntity(usuario, nuevoRol, nuevaPassword);

        UserModel actualizado = userRepo.save(usuario);
        return UserRolResponseDto.fromEntity(actualizado);
    }
// no exponer al controller
    @Transactional
    public UserModel buscarCorreo(String correo){
        UserModel user=  userRepo.findByCorreo(correo);
        if (user!=null){
            return  user;
        }
        throw new EmptyResultDataAccessException("correo "+correo+" no registrado", 1);
    }

    @Transactional
    public void eliminarUsuario(UserRolResponseDto dto) {
        UserModel usuario = userRepo.findByCorreo(dto.correo());
        if (usuario== null){
            throw new EmptyResultDataAccessException("correo "+dto.correo()+" no registrado", 1);
        }
        userRepo .delete(usuario);
    }

    //roles 

    @Transactional
    public RolCreateDto crearRol(RolCreateDto dto) {
        RolModel guardado = rolRepo.save(RolCreateDto.createRol(dto));
        return RolCreateDto.response(guardado);
    }

    @Transactional(readOnly = true)
    public List<RolCreateDto> listarRoles() {
        return rolRepo.findAll().stream()
                .map(RolCreateDto::response)
                .toList();
    }

    @Transactional
    public RolCreateDto actualizarRol(String nombreActual, RolCreateDto dto) {
        RolModel rolExistente = rolRepo.findByNombre(nombreActual);
        if (rolExistente == null) {
            throw new EmptyResultDataAccessException("rol " + nombreActual + " no encontrado", 1);
        }

        RolModel actualizado = rolRepo.save(RolCreateDto.update(rolExistente.getId(), dto));
        return RolCreateDto.response(actualizado);
    }

    @Transactional
    public void eliminarRol(String nombre) {
        RolModel rolExistente = rolRepo.findByNombre(nombre);
        if (rolExistente == null) {
            throw new EmptyResultDataAccessException("rol " + nombre + " no encontrado", 1);
        }

        rolRepo.delete(rolExistente);
    }
}
