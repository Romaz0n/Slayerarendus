package org.osbot.maestro.script.slayer.utils.banking;

import org.osbot.maestro.script.slayer.utils.slayeritem.SlayerItem;

public class WithdrawRequest extends BankRequest {

    public WithdrawRequest(SlayerItem item, boolean needExact) {
        super(item, needExact);
    }

    // FIX: Return actual item name instead of null
    public String getItemName() {
        return getItem() != null ? getItem().getName() : "Unknown";
    }
}