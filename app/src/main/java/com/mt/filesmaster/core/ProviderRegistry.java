package com.mt.filesmaster.core;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ProviderRegistry {
    private static final Map<String, StorageProvider> PROVIDERS = new ConcurrentHashMap<>();

    private ProviderRegistry() {
    }

    public static void register(StorageProvider provider) {
        PROVIDERS.put(provider.id(), provider);
    }

    public static StorageProvider get(String id) {
        return PROVIDERS.get(id);
    }
}
