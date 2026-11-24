package com.mahghuuuls.setworked.integration;

public enum IntegrationMode {
    INTEGRATED("Integrated"),
    HIDE_ORIGINAL_ONLY("Hide original only"),
    DISABLED("Disabled");

    private final String label;

    IntegrationMode(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }

    public static IntegrationMode parse(String value) {
        if (value == null) {
            return INTEGRATED;
        }
        for (IntegrationMode mode : values()) {
            if (mode.label.equalsIgnoreCase(value.trim())) {
                return mode;
            }
        }
        return null;
    }
}
