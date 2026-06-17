package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import com.example.demo.repository.*;
import com.example.demo.entity.*;
import java.util.List;

@Component
public class DatabaseMigrationRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ClientRepository clientRepository;
    private final LawyerRepository lawyerRepository;
    private final CaseRepository caseRepository;
    private final HearingRepository hearingRepository;

    public DatabaseMigrationRunner(UserRepository userRepository, ClientRepository clientRepository,
            LawyerRepository lawyerRepository, CaseRepository caseRepository, HearingRepository hearingRepository) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.lawyerRepository = lawyerRepository;
        this.caseRepository = caseRepository;
        this.hearingRepository = hearingRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // Find the first user in the database
        List<User> users = userRepository.findAll();
        if (users.isEmpty()) {
            return;
        }
        User defaultUser = users.get(0);
        Long defaultUserId = defaultUser.getId();

        // Migrate Clients
        List<Client> clients = clientRepository.findAll();
        for (Client client : clients) {
            if (client.getCreatedBy() == null) {
                client.setCreatedBy(defaultUserId);
                clientRepository.save(client);
            }
        }

        // Migrate Lawyers
        List<Lawyer> lawyers = lawyerRepository.findAll();
        for (Lawyer lawyer : lawyers) {
            if (lawyer.getCreatedBy() == null) {
                lawyer.setCreatedBy(defaultUserId);
                lawyerRepository.save(lawyer);
            }
        }

        // Migrate Cases
        List<LegalCase> cases = caseRepository.findAll();
        for (LegalCase c : cases) {
            if (c.getCreatedBy() == null) {
                c.setCreatedBy(defaultUserId);
                caseRepository.save(c);
            }
        }

        // Migrate Hearings
        List<Hearing> hearings = hearingRepository.findAll();
        for (Hearing h : hearings) {
            if (h.getCreatedBy() == null) {
                h.setCreatedBy(defaultUserId);
                hearingRepository.save(h);
            }
        }
    }
}
