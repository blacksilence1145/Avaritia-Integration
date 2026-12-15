package committee.nova.mods.avaritia_integration.integrations.mekanism.common.inventory.container.tile;

import committee.nova.mods.avaritia_integration.integrations.mekanism.common.registries.MekIntegrationContainerTypes;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.tile.factory.TileEntityChemicalToItemMIFactory;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.tile.factory.TileEntityMIFactory;
import committee.nova.mods.avaritia_integration.integrations.mekanism.common.util.MekIntegrationUtils;

import net.minecraft.world.entity.player.Inventory;
import net.neoforged.fml.ModList;

import fr.iglee42.evolvedmekanism.tiers.EMFactoryTier;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.tier.FactoryTier;

public class MekIntegrationFactoryContainer extends MekanismTileContainer<TileEntityMIFactory<?>> {

    public MekIntegrationFactoryContainer(int id, Inventory inv, TileEntityMIFactory<?> tile) {
        super(MekIntegrationContainerTypes.FACTORY, id, inv, tile);
    }

    @Override
    protected int getInventoryYOffset() {
        if (tile.hasSecondaryResourceBar()) {
            return 95;
        }
        if (tile instanceof TileEntityChemicalToItemMIFactory<?>) {
            return 98;
        }
        return 85;
    }

    @Override
    protected int getInventoryXOffset() {
        return MekIntegrationUtils.factoryInventoryXOffset(tile.tier);
    }
}
