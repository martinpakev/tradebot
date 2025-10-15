package com.example.tradebot.controller;

import com.example.tradebot.data.entity.Position;
import com.example.tradebot.dto.PositionResponseDto;
import com.example.tradebot.mapper.PositionMapper;
import com.example.tradebot.service.contracts.IPositionService;
import com.example.tradebot.service.impl.PositionService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/positions")
public class PositionController {

    private final IPositionService positionService;

    public PositionController(IPositionService positionService) {
        this.positionService = positionService;
    }

    @GetMapping("/{accountId}")
    public List<PositionResponseDto> getPositionsByAccount(@PathVariable Long accountId) {
        List<Position> positions = positionService.getPositionsByAccount(accountId);
        return positions.stream()
                .map(PositionMapper::toResponse)
                .toList();
    }
}