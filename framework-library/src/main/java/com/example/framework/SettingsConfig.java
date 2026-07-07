package com.example.framework;

// Configuration class for settings management. This is what each feature provides to the framework.
public class SettingsConfig {
    private final String id;
    private final Class<?> dtoClass;
    private final Class<?> modelClass;
    private final SettingsMapper<?, ?> mapper;
    private final SettingsValidator<?> validator;

    private SettingsConfig(Builder b) {
        this.id = b.id;
        this.dtoClass = b.dtoClass;
        this.modelClass = b.modelClass;
        this.mapper = b.mapper;
        this.validator = b.validator;
    }

    public static Builder builder() { return new Builder(); }

    public String getId() { return id; }
    public Class<?> getDtoClass() { return dtoClass; }
    public Class<?> getModelClass() { return modelClass; }
    public SettingsMapper<?, ?> getMapper() { return mapper; }
    public SettingsValidator<?> getValidator() { return validator; }

    public static class Builder {
        private String id;
        private Class<?> dtoClass;
        private Class<?> modelClass;
        private SettingsMapper<?, ?> mapper;
        private SettingsValidator<?> validator;

        public Builder id(String id) { this.id = id; return this; }
        public Builder dtoClass(Class<?> dtoClass) { this.dtoClass = dtoClass; return this; }
        public Builder modelClass(Class<?> modelClass) { this.modelClass = modelClass; return this; }
        public Builder mapper(SettingsMapper<?, ?> mapper) { this.mapper = mapper; return this; }
        public Builder validator(SettingsValidator<?> validator) { this.validator = validator; return this; }

        public SettingsConfig build() {
            if (id == null || dtoClass == null || modelClass == null || mapper == null) {
                throw new IllegalArgumentException("id, dtoClass, modelClass, mapper are required");
            }
            return new SettingsConfig(this);
        }
    }
}