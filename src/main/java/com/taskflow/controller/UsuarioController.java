package com.taskflow.controller;

import com.taskflow.dto.UsuarioCreateRequest;
import com.taskflow.dto.UsuarioResponse;
import com.taskflow.entity.Usuario;
import com.taskflow.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.boot.autoconfigure.graphql.GraphQlProperties;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {
    private final UsuarioService usuarioService;
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }
    @GetMapping
    public List<UsuarioResponse> listarUsuarios() {
        return usuarioService.listarUsuarios();
    }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse crearUsuario(@Valid @RequestBody UsuarioCreateRequest request){
        return usuarioService.crearUsuario(request);
    }

    @PatchMapping("/{id}/desactivar")
    public UsuarioResponse desactivarUsuario(@PathVariable Long id){
        return usuarioService.desactivarUsuario(id);
    }

}
