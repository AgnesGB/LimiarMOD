package net.haruzinho.Limiar.aptitude;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.common.util.LazyOptional;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Capability para armazenar dados de profissões do jogador
 */
public class ProfessionCapability implements INBTSerializable<CompoundTag> {
    public static final Capability<ProfessionCapability> INSTANCE = CapabilityManager.get(new CapabilityToken<>() {});

    private final ProfessionData data = new ProfessionData();

    public ProfessionData getData() {
        return data;
    }

    @Override
    public CompoundTag serializeNBT() {
        return data.save();
    }

    @Override
    public void deserializeNBT(CompoundTag nbt) {
        data.load(nbt);
    }

    /**
     * Provider para anexar a capability aos jogadores
     */
    public static class Provider implements ICapabilityProvider, INBTSerializable<CompoundTag> {
        private final ProfessionCapability capability = new ProfessionCapability();
        private final LazyOptional<ProfessionCapability> optional = LazyOptional.of(() -> capability);

        @Override
        public @NotNull <T> LazyOptional<T> getCapability(@NotNull Capability<T> cap, @Nullable Direction side) {
            if (cap == INSTANCE) {
                return optional.cast();
            }
            return LazyOptional.empty();
        }

        @Override
        public CompoundTag serializeNBT() {
            return capability.serializeNBT();
        }

        @Override
        public void deserializeNBT(CompoundTag nbt) {
            capability.deserializeNBT(nbt);
        }

        public void invalidate() {
            optional.invalidate();
        }
    }
}





