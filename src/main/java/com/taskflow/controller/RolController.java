package com.taskflow.controller;

import com.taskflow.dto.RolResponse;
import com.taskflow.service.RolService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    private final RolService rolService;
    public RolController(RolService rolService) {
        this.rolService = rolService;
    }
    @GetMapping
    public List<RolResponse> listarRoles() {
        return rolService.listarRoles();
    }
}
