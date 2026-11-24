package com.example.starter;

import org.springframework.stereotype.Component;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.HashMap;
import java.util.Map;

/** Keeps connections in a JSON file that only the current user can read. */
@Component
public class FileTokenStore implements TokenStore {

    private static final Path PATH = Path.of("data", "connections.json");

    private final JsonMapper json;

    public FileTokenStore(JsonMapper json) {
        this.json = json;
    }

    @Override
    public synchronized void save(Connection connection) {
        try {
            if (Files.notExists(PATH)) {
                Files.createDirectories(PATH.getParent(), PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rwx------")));
                Files.createFile(PATH, PosixFilePermissions.asFileAttribute(PosixFilePermissions.fromString("rw-------")));
                Files.writeString(PATH, "{}");
            }
            Map<Long, Connection> connections = json.readValue(PATH.toFile(), new TypeReference<HashMap<Long, Connection>>() {});
            connections.put(connection.companyId(), connection);
            json.writerWithDefaultPrettyPrinter().writeValue(PATH.toFile(), connections);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
