package com.example.starter;

/** {@code organizationNumber} is blank for companies without a Norwegian organization number. */
public record Company(long id, String name, String organizationNumber) {}
