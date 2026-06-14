private String callClaudeAPI(String systemPrompt, String userMessage) {
    try {
        RestTemplate rest = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", ANTHROPIC_API_KEY);
        headers.set("anthropic-version", "2023-06-01");

        Map<String, Object> body = new HashMap<>();
        body.put("model", "claude-3-5-sonnet-latest");
        body.put("max_tokens", 1024);
        body.put("system", systemPrompt);
        body.put("messages", List.of(
                Map.of(
                        "role", "user",
                        "content", userMessage
                )
        ));

        HttpEntity<Map<String, Object>> entity =
                new HttpEntity<>(body, headers);

        ResponseEntity<Map> response =
                rest.postForEntity(
                        ANTHROPIC_URL,
                        entity,
                        Map.class
                );

        if (response.getBody() == null) {
            return "No response from AI.";
        }

        Map<String, Object> responseBody = response.getBody();

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> content =
                (List<Map<String, Object>>) responseBody.get("content");

        if (content == null || content.isEmpty()) {
            return "No content returned by AI.";
        }

        return (String) content.get(0).get("text");

    } catch (Exception e) {
        e.printStackTrace();
        return "Error contacting AI: " + e.getMessage();
    }
}