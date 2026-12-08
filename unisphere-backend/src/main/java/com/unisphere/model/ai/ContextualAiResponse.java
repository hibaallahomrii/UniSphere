package com.unisphere.model.ai;

import java.util.List;

/**
 * Réponse structurée de l'assistant contextuel UniSphere (OpenRouter / Claude).
 * Indique toujours de façon transparente si le fournisseur IA distant est configuré et disponible.
 */
public record ContextualAiResponse(
        boolean aiConfigured,
        boolean modelAvailable,
        String provider,
        String model,
        String module,
        String answer,
        List<String> highlights,
        String suggestedAction,
        String notice
) {
}
