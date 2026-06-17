package com.example.demo.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ClientRequestDTO;
import com.example.demo.dto.ClientResponseDTO;
import com.example.demo.entity.Client;
import com.example.demo.entity.User;
import com.example.demo.exception.DuplicateResourceException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.ClientMapper;
import com.example.demo.repository.ClientRepository;

@Service
public class ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientService(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @Transactional
    public ClientResponseDTO createClient(ClientRequestDTO request, Long userId) {
        validateDuplicateEmail(request.getEmail(), null);
        Client client = clientMapper.toEntity(request);
        client.setCreatedBy(userId);
        return clientMapper.toResponse(saveClient(client));
    }

    @Transactional(readOnly = true)
    public List<ClientResponseDTO> getAllClients(String search, User user) {
        List<Client> clients;
        if (user != null && user.isAdminOrSuperAdmin()) {
            clients = (search != null && !search.isBlank())
                    ? clientRepository.search(search.trim())
                    : clientRepository.findAll();
        } else {
            Long userId = (user != null) ? user.getId() : -1L;
            clients = (search != null && !search.isBlank())
                    ? clientRepository.searchByCreatedBy(search.trim(), userId)
                    : clientRepository.findByCreatedBy(userId);
        }
        return clients.stream().map(clientMapper::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public ClientResponseDTO getClientById(Long id) {
        return clientMapper.toResponse(findClientById(id));
    }

    @Transactional
    public ClientResponseDTO updateClient(Long id, ClientRequestDTO request) {
        Client existingClient = findClientById(id);
        validateDuplicateEmail(request.getEmail(), id);
        clientMapper.updateEntity(request, existingClient);
        return clientMapper.toResponse(saveClient(existingClient));
    }

    @Transactional
    public void deleteClient(Long id) {
        Client existingClient = findClientById(id);
        existingClient.softDelete();
        clientRepository.save(existingClient);
    }

    public Client findClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client not found with id: " + id));
    }

    private Client saveClient(Client client) {
        try {
            return clientRepository.save(client);
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException("Client email already exists");
        }
    }

    private void validateDuplicateEmail(String email, Long excludeId) {
        if (email == null || email.isBlank()) {
            return;
        }
        if (clientRepository.existsByEmailIgnoreCase(email)) {
            Client existing = clientRepository.findAll().stream()
                    .filter(c -> c.getEmail() != null && c.getEmail().equalsIgnoreCase(email))
                    .findFirst()
                    .orElse(null);
            if (existing != null && (excludeId == null || !existing.getId().equals(excludeId))) {
                throw new DuplicateResourceException("Client email already exists: " + email);
            }
        }
    }
}
