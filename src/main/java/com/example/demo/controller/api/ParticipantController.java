package com.example.demo.controller.api;

import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.models.Participant;
import com.example.demo.repository.ParticipantRepository;

@RestController
@RequestMapping("api/participant")
@CrossOrigin(origins = "http://localhost:3000")
public class ParticipantController {
    private final ParticipantRepository participantRepository;

    @Autowired
    public ParticipantController(ParticipantRepository participantRepository) {
        this.participantRepository = participantRepository;
    }

    @GetMapping
    public List<Participant> findAll() {
        return participantRepository.findAll();
    }

    @GetMapping("{id}")
    public Participant findById(@PathVariable(required = true) Long id) {
        return participantRepository.findById(id).orElse(null);
    }

    @PostMapping
    public Boolean save(@RequestBody Participant participant) {
        participantRepository.save(participant);
        return participantRepository.findById(participant.getId()).isPresent();
    }

    @DeleteMapping("{id}")
    public Boolean delete(@PathVariable(required = true) Long id) {
        participantRepository.deleteById(id);
        return !participantRepository.findById(id).isPresent();
    }

    @GetMapping("/winner")
    public Participant getWinner() {
        List<Participant> participants = participantRepository.findAll();
        Participant winner = participants.stream()
                .filter(Participant::getIsWinner)
                .findFirst()
                .orElse(null);

        if (winner != null) {
            Participant result = new Participant();
            result.setId(winner.getId());
            result.setName(winner.getName());
            result.setIsWinner(true);

            winner.setIsWinner(false);
            participantRepository.save(winner);

            return result;
        }
        return null;
    }

    @PutMapping("/winner/{id}")
    public Participant setWinner(@PathVariable Long id) {
        Participant winner = participantRepository.findById(id).orElseThrow();
        winner.setIsWinner(true);
        return participantRepository.save(winner);
    }

    @PutMapping("/not-winner/{id}")
    public Participant setNotWinner(@PathVariable Long id) {
        Participant winner = participantRepository.findById(id).orElseThrow();
        winner.setIsWinner(false);
        return participantRepository.save(winner);
    }
}
