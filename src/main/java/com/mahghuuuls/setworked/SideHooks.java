package com.mahghuuuls.setworked;

import com.mahghuuuls.setworked.integration.SourcePresentation;
import com.mahghuuuls.setworked.network.ModeMessage;
import com.mahghuuuls.setworked.network.CrystaliteAttributeMessage;
import net.minecraft.network.INetHandler;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;

public class SideHooks {
    public boolean installClientBridge(SimpleNetworkWrapper channel) {
        return true;
    }

    public void setSageTooltipSource(SourcePresentation presentation) {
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

    public void receiveCrystaliteAttribute(INetHandler connection, CrystaliteAttributeMessage observation) {
    }
}
