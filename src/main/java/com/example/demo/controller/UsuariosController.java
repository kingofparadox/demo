package com.example.demo.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.service.UsuariosService;
import com.example.demo.shared.sharedUserRol.RolCreateDto;
import com.example.demo.shared.sharedUserRol.UserRolCreateDto;
import com.example.demo.shared.sharedUserRol.UserRolLoginDto;
import com.example.demo.shared.sharedUserRol.UserRolResponseDto;
import com.example.demo.shared.sharedUserRol.UserRolUpdateDto;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
@Tag(name = "Usuarios y Roles", description = "Gestión de usuarios, autenticación y roles del sistema")
public class UsuariosController {

    private final UsuariosService usuariosService;

    // --- Usuarios ---

    @Operation(
        summary = "Crear usuario",
        description = "Registra un nuevo usuario asignándole un rol existente y encriptando su contraseña"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Usuario creado correctamente"),
        @ApiResponse(responseCode = "400", description = "Datos inválidos en el DTO", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping
    public ResponseEntity<UserRolResponseDto> crearUsuario(@Valid @RequestBody UserRolCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosService.createUser(dto));
    }

    @Operation(
        summary = "Listar usuarios",
        description = "Devuelve todos los usuarios registrados"
    )
    @ApiResponse(responseCode = "200", description = "Listado obtenido correctamente")
    @GetMapping
    public ResponseEntity<List<UserRolResponseDto>> listarUsuarios() {
        return ResponseEntity.ok(usuariosService.listar());
    }

    @Operation(
        summary = "Iniciar sesión",
        description = "Valida correo y contraseña del usuario"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Login exitoso"),
        @ApiResponse(responseCode = "401", description = "Credenciales inválidas", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "404", description = "Correo no registrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping("/login")
    public ResponseEntity<UserRolResponseDto> login(@Valid @RequestBody UserRolLoginDto dto) {
        return ResponseEntity.ok(usuariosService.login(dto));
    }

    @Operation(
        summary = "Actualizar usuario",
        description = "Actualiza datos, rol o contraseña de un usuario existente según su correo"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Usuario actualizado"),
        @ApiResponse(responseCode = "404", description = "Usuario o rol no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @PutMapping
    public ResponseEntity<UserRolResponseDto> actualizarUsuario(@Valid @RequestBody UserRolUpdateDto dto) {
        return ResponseEntity.ok(usuariosService.actualizarUsuario(dto));
    }

    @Operation(
        summary = "Eliminar usuario",
        description = "Elimina un usuario según el correo enviado en el cuerpo"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Usuario eliminado"),
        @ApiResponse(responseCode = "404", description = "Usuario no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping
    public ResponseEntity<Void> eliminarUsuario(@Valid @RequestBody UserRolResponseDto dto) {
        usuariosService.eliminarUsuario(dto);
        return ResponseEntity.noContent().build();
    }

    // --- Roles ---

    @Operation(
        summary = "Crear rol",
        description = "Registra un nuevo rol en el sistema"
    )
    @ApiResponse(responseCode = "201", description = "Rol creado correctamente")
    @PostMapping("/roles")
    public ResponseEntity<RolCreateDto> crearRol(@Valid @RequestBody RolCreateDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuariosService.crearRol(dto));
    }

    @Operation(
        summary = "Listar roles",
        description = "Devuelve todos los roles disponibles"
    )
    @ApiResponse(responseCode = "200", description = "Listado de roles obtenido")
    @GetMapping("/roles")
    public ResponseEntity<List<RolCreateDto>> listarRoles() {
        return ResponseEntity.ok(usuariosService.listarRoles());
    }

    @Operation(
        summary = "Actualizar rol",
        description = "Modifica un rol existente identificado por su nombre actual"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Rol actualizado"),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @PutMapping("/roles/{nombreActual}")
    public ResponseEntity<RolCreateDto> actualizarRol(
            @PathVariable String nombreActual,
            @Valid @RequestBody RolCreateDto dto
    ) {
        return ResponseEntity.ok(usuariosService.actualizarRol(nombreActual, dto));
    }

    @Operation(
        summary = "Eliminar rol",
        description = "Elimina un rol existente por su nombre"
    )
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Rol eliminado"),
        @ApiResponse(responseCode = "404", description = "Rol no encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @DeleteMapping("/roles/{nombre}")
    public ResponseEntity<Void> eliminarRol(@PathVariable String nombre) {
        usuariosService.eliminarRol(nombre);
        return ResponseEntity.noContent().build();
    }
}