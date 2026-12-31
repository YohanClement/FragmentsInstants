package com.fragmentsinstants.application;

import java.math.BigDecimal;

public record TagShare( Long tagId, String tagName, int durationMinutes, BigDecimal percentage) {
    
}
