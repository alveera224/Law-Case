package com.example.demo.mapper;

import org.springframework.stereotype.Component;

import com.example.demo.dto.ClientRequestDTO;
import com.example.demo.dto.ClientResponseDTO;
import com.example.demo.entity.Client;

@Component
public class ClientMapper {

    public void updateEntity(ClientRequestDTO request, Client client) {
        client.setFullName(request.getFullName());
        client.setEmail(request.getEmail());
        client.setPhone(request.getPhone());
        client.setAddress(request.getAddress());
        client.setCaseType(request.getCaseType());
    }

    public Client toEntity(ClientRequestDTO request) {
        Client client = new Client();
        updateEntity(request, client);
        return client;
    }

    public ClientResponseDTO toResponse(Client client) {
        ClientResponseDTO response = new ClientResponseDTO();
        response.setId(client.getId());
        response.setFullName(client.getFullName());
        response.setEmail(client.getEmail());
        response.setPhone(client.getPhone());
        response.setAddress(client.getAddress());
        response.setCaseType(client.getCaseType());
        response.setCreatedAt(client.getCreatedAt());
        response.setUpdatedAt(client.getUpdatedAt());
        return response;
    }
}
