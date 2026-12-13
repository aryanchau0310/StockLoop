
package com.stockloop.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.stockloop.dto.response.MatchResponse;
import com.stockloop.service.MatchService;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    @PostMapping("/generate")
    public ResponseEntity<List<MatchResponse>> generateMatches() {
        return ResponseEntity.ok(matchService.generateMatches());
    }

    @GetMapping
    public ResponseEntity<List<MatchResponse>> getMyMatches() {
        return ResponseEntity.ok(matchService.getMyMatches());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchResponse> getMatchById(
            @PathVariable Long id) {
        return ResponseEntity.ok(matchService.getMatchById(id));
    }
}
