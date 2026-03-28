package com.spring.ai._5geminiapi;

import java.util.List;

public record ModelListResponse(String object, List<GeminiModel> data) {
}