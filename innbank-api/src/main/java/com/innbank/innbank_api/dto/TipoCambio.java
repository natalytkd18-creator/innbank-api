package com.innbank.innbank_api.dto;

import java.math.BigDecimal;
import java.util.Map;


public record TipoCambio(String id, String base, Map<String, BigDecimal> rates) {
}
