package org.example.entity;

import java.math.BigDecimal;

public record PositionView(String symbol, BigDecimal quantity) {}