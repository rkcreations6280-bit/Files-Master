package com.mt.filesmaster;

import android.app.Application;
import com.mt.filesmaster.core.ProviderRegistry;
import com.mt.filesmaster.provider.local.LocalProvider;

public class App extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        ProviderRegistry.register(new LocalProvider());
    }
}
