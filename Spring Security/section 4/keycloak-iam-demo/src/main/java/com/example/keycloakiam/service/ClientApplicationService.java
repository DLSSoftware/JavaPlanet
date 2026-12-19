package com.example.keycloakiam.service;

import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.example.keycloakiam.entity.ClientApplication;
import com.example.keycloakiam.repository.ClientApplicationRepository;

@Service
public class ClientApplicationService {

    private final ClientApplicationRepository clientApplicationRepository;

    public ClientApplicationService(ClientApplicationRepository clientApplicationRepository) {
        this.clientApplicationRepository = clientApplicationRepository;
    }

    public ClientApplication register(ClientApplication app) {
        if (clientApplicationRepository.existsByClientId(app.getClientId())) {
            throw new IllegalArgumentException("Client already registered: " + app.getClientId());
        }
        return clientApplicationRepository.save(app);
    }

    public List<ClientApplication> findAll() {
        return clientApplicationRepository.findAll();
    }

    public void delete(Long id) {
        if (!clientApplicationRepository.existsById(id)) {
            throw new NoSuchElementException("Client not found with id " + id);
        }
        clientApplicationRepository.deleteById(id);
    }
}
