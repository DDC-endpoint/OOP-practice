package edu.practice.toolhire.dto;

import java.util.List;
import java.util.Map;

/**
 * countByRisk maps a risk level to how many reported hires have it, in ascending key order.
 * highestCostId is the ID of the first hire in the list, or null when no hire qualifies.
 */
public record HireReport(int minRisk, int count, long totalPence, Long highestCostId,
                         Map<Integer, Integer> countByRisk, List<Quote> hires) {
}
