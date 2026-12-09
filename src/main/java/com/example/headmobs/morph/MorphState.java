package com.example.headmobs.morph;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Quem esta transformado em que. Dois mapas porque em mundo single-player cliente e servidor rodam na mesma JVM. */
public final class MorphState {
    public static final Map<UUID, String> SERVER = new HashMap<>();
    public static final Map<UUID, String> CLIENT = new HashMap<>();

    private MorphState() {}
}
