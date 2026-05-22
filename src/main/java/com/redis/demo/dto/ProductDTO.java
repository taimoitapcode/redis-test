package com.redis.demo.dto;

import java.math.BigDecimal;

public record ProductDTO(Long id, String name, BigDecimal price) {
}
