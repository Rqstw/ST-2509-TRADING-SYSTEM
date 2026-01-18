package org.example.entity;

import java.math.BigDecimal;

public record Asset(long id, String symbol, String name, BigDecimal price) {}
