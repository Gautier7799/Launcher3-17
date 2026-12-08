package androidx.appfunctions.service;

import java.util.function.Supplier;

public class AppFunctionConfiguration {
    public interface Provider {
        AppFunctionConfiguration getAppFunctionConfiguration();
    }

    public static class Builder {
        public Builder addEnclosingClassFactory(
                Class<?> enclosingClass, Supplier<?> factory) {
            return this;
        }

        public AppFunctionConfiguration build() {
            return new AppFunctionConfiguration();
        }
    }
}
