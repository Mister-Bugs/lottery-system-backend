package com.misterbugs.engineer.service.impl;

import com.misterbugs.engineer.dto.HealthDTO;
import com.misterbugs.engineer.service.HealthService;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class HealthServiceImpl implements HealthService {

    @Override
    public HealthDTO getHealth() {
        return new HealthDTO(
                "ok",
                "lottery-system-backend",
                Instant.now().toString()
        );
    }
}
