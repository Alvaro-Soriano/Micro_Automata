package com.micro_infra.messages;

public enum messageType {
  JSON("JSON"),
  STRING("STRING"),
  ERROR("ERROR");

  private final String value;

  messageType(String value){
    this.value = value;
  }

  @Override
  public String toString() {
    return this.value;
  }
}
