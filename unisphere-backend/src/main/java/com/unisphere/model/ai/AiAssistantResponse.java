package com.unisphere.model.ai;

import java.util.List;

public record AiAssistantResponse(
        String answer,
        List<String> highlights,
        String suggestedAction
) {
}
