package utils;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import commons.GlobalConstants;

/** Reads the test data of testData/jsonData. */
public final class JsonUtils {

    private static final ObjectMapper MAPPER = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);

    private JsonUtils() {
    }

    public static <T> T read(String file, TypeReference<T> type) {
        Path path = GlobalConstants.TEST_DATA.resolve(file);
        try {
            return MAPPER.readValue(path.toFile(), type);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read the test data " + path, e);
        }
    }
}
