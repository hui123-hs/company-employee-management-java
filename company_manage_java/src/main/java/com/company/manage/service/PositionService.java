package com.company.manage.service;

import com.company.manage.entity.Position;
import com.company.manage.mapper.PositionMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PositionService {

    private final PositionMapper positionMapper;

    public PositionService(PositionMapper positionMapper) {
        this.positionMapper = positionMapper;
    }

    public List<Position> listAll() {
        return positionMapper.selectAllOrdered();
    }
}
