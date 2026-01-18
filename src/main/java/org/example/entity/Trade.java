package org.example.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Trade(long id, long userId, long assetId, String side,
                    BigDecimal quantity, BigDecimal price, BigDecimal total,
                    LocalDateTime createdAt) {}