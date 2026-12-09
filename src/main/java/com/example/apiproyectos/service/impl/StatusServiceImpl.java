package com.example.apiproyectos.service.impl;

import org.springframework.stereotype.Service;

import com.example.apiproyectos.persistance.model.Status;
import com.example.apiproyectos.persistance.repository.StatusRepository;
import com.example.apiproyectos.service.StatusService;

import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class StatusServiceImpl implements StatusService {

    StatusRepository statusRepository;

    @Override
    public Status getStatusById(Integer id) {
        return statusRepository.findById(id).orElse(null);
    }

}
