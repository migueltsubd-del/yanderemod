package com.yanderemod.client;

import net.minecraft.client.Minecraft;

/** Codigo solo de cliente. Solo se llama desde ramas con level.isClientSide. */
public final class ClientHooks {
    private ClientHooks() {}

    public static void openCharacterScreen() {
        Minecraft.getInstance().setScreen(new CharacterSelectScreen());
    }
}
