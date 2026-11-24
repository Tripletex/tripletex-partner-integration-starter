package com.example.starter;

/** One refresh token per customer company. Replace the file store with your database before production. */
public interface TokenStore {

    record Connection(long companyId, String companyName, String refreshToken) {}

    void save(Connection connection);
}
