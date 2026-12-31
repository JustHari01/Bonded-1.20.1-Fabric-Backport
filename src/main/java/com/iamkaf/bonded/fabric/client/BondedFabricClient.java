package com.iamkaf.bonded.fabric.client;

import com.iamkaf.bonded.Bonded;
import com.iamkaf.bonded.BondedClient;
import net.fabricmc.api.ClientModInitializer;

public final class BondedFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BondedClient.init();
    }
}
