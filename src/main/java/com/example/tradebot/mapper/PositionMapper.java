package com.example.tradebot.mapper;

import com.example.tradebot.data.entity.Position;
import com.example.tradebot.dto.PositionResponseDto;

public class PositionMapper {

    public static PositionResponseDto toResponse(Position position) {
        PositionResponseDto response = new PositionResponseDto();
        response.setId(position.getId());
        response.setSymbol(position.getSymbol());
        response.setQuantity(position.getQuantity());
        response.setAvgPrice(position.getAvgPrice());
        response.setUpdatedAt(position.getUpdatedAt());
        return response;
    }
}
