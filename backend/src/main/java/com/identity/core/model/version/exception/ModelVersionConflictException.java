package com.identity.core.model.version.exception;

public class ModelVersionConflictException extends IllegalStateException {
  public ModelVersionConflictException(String version) {
    super("ML model version " + version + " has conflicting metadata");
  }
}
