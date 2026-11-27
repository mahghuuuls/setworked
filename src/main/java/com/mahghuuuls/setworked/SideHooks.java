package com.mahghuuuls.setworked;

import com.mahghuuuls.setworked.network.ModeMessage;
import net.minecraft.network.INetHandler;

public class SideHooks {
    public boolean installClientBridge() {
        return true;
    }

    public void setAetherTooltipSource(boolean verified) {
    }

    public void setCqrTooltipSource(boolean verified) {
    }

    public void setEndExpansionTooltipSource(boolean verified) {
    }

    public void setBetterEndTooltipSource(boolean verified) {
    }

    public void setAncientBeastsTooltipSource(boolean verified) {
    }

    public void setDungeonAdditionsTooltipSource(boolean verified) {
    }

    public void setShipwrecksTooltipSource(boolean verified) {
    }

    public void setStygianTooltipSource(boolean verified) {
    }

    public void receivePolicy(INetHandler connection, ModeMessage policy) {
    }
}
