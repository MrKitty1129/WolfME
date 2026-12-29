package com.bbwolf;

import java.io.IOException;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

/** Embedded game data loaded from the JAR classpath. */
final class ResourceDataSource implements DataSource {
    private final String base;
    ResourceDataSource(String base) { this.base = base; }

    public boolean has(String name) {
    InputStream in = getClass().getResourceAsStream(base + name);
    if (in == null) return false;
    in.close();
    return true;
    }

    public byte[] read(String name) throws IOException {
        InputStream in = getClass().getResourceAsStream(base + name);
        if (in == null) return null;
        try {
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int n;
            while ((n = in.read(chunk)) != -1)
                buf.write(chunk, 0, n);
            return buf.toByteArray();
        } finally { in.close(); }
    }

    static Assets load() throws IOException {
        String[] editions = { "wl6", "wl1" };
        for (int i = 0; i < editions.length; i++) {
            String ext = editions[i];
            ResourceDataSource s = new ResourceDataSource("/" + ext + "/");
            if (s.has("vswap." + ext)) return new Assets(s, ext);
        }
        throw new IOException("No embedded Wolf3DBB data found.");
    }
}   
