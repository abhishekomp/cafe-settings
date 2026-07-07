package com.example.framework;

// What it is: Contract for business validation on the internal Model.
// Why it's important: Ensures that the Model adheres to business rules before processing or persistence.
// How to use it: Implement this interface for specific Model types and define validation logic in the validate method.
// Why it exists: Validation rules differ by feature. The framework calls the validator if provided; if validation fails, it throws ValidationException and the controller returns 400.
public interface SettingsValidator<M> {

    // Validates the internal Model object
    void validate(M model) throws ValidationException;
}