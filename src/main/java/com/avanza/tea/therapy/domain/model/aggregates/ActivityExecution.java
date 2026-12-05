package com.avanza.tea.therapy.domain.model.aggregates;

import java.time.LocalDate;

public record ActivityExecution(Long idExecution, Long idActivityDetail, LocalDate executionDate, boolean completed) {}
