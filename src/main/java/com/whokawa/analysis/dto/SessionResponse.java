package com.whokawa.analysis.dto;

import com.whokawa.analysis.AnalysisStatus;

public record SessionResponse(Long id, AnalysisStatus status) {
}
