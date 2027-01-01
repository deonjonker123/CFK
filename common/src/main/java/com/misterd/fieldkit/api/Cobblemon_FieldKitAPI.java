package com.misterd.fieldkit.api;

import java.lang.reflect.InvocationTargetException;

public class Cobblemon:FieldKitAPI {

    public static final String MOD_ID = "fieldkit";

    private static final InternalMethods __internalMethods;

    static {
        try {
            __internalMethods = (InternalMethods) Class.forName("com.misterd.fieldkit.InternalMethodsImpl").getConstructor().newInstance();
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException | NoSuchMethodException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

}
