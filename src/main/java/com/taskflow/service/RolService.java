package com.taskflow.service;

import com.taskflow.dto.RolResponse;
import com.taskflow.repository.RolRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RolService {

    private final RolRepository rolRepository;

    public RolService(RolRepository rolRepository){
        this.rolRepository = rolRepository;
    }

    public List<RolResponse> listarRoles() {
        return rolRepository.findAll()
                .stream()
                .map(rol -> new RolResponse(rol.getId(), rol.getNombre(), rol.getDescripcion()))
                .toList();
    }
}
