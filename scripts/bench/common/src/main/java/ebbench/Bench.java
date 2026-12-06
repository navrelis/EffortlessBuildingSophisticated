package ebbench;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/** Shared bits of the benchmark harness (dev-only, see scripts/bench/README.md). */
public final class Bench {
    public static final Logger LOGGER = LoggerFactory.getLogger("ebbench");
    public static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    /** Prefix of the system chat lines the bench server sends to the bench client. */
    public static final String CHAT_PREFIX = "[ebbench] ";

    private Bench() {
    }

    public static boolean isClientMode() {
        return "client".equals(System.getProperty("ebbench.mode"));
    }

    public static Path outDir() {
        return Path.of(System.getProperty("ebbench.out", "ebbench-out"));
    }

    public static synchronized void appendJsonLine(String file, Object record) {
        try {
            Path dir = outDir();
            Files.createDirectories(dir);
            Files.writeString(dir.resolve(file), GSON.toJson(record) + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            LOGGER.error("Could not write {}", file, e);
        }
    }

    /** Heap in use after a full GC, in MiB. */
    public static double usedHeapAfterGcMiB() {
        System.gc();
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024.0 * 1024.0);
    }
}
