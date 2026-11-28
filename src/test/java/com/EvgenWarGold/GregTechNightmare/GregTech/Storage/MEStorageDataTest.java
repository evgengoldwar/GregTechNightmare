package com.EvgenWarGold.GregTechNightmare.GregTech.Storage;

import java.math.BigInteger;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import org.junit.jupiter.api.Test;

import appeng.api.config.FuzzyMode;
import appeng.api.storage.StorageChannel;
import appeng.api.storage.data.IAEStack;
import appeng.api.storage.data.IAEStackType;
import appeng.api.storage.data.IAETagCompound;
import appeng.api.storage.data.IItemList;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.ObjectLongPair;

/** Runs without a Minecraft client. The ledger and NBT code are real; AE item registration is replaced by fixtures. */
public final class MEStorageDataTest {

    @Test
    void storageLedger() {
        MEStorageData data = empty();
        IAEStack<?> iron = stack("item:iron");
        IAEStack<?> water = stack("fluid:water");
        equal(8, data.items.insertable(iron, 1, false), "eight items per byte");
        data.items.change(iron, 7);
        equal(1, data.items.insertable(iron, 1, false), "partial byte can be filled");
        equal(0, data.fluids.insertable(water, 1, false), "shared capacity excludes fluids when full");
        data.fluids.change(water, 1000);
        equal(
            2,
            data.getUsedBytes()
                .longValueExact(),
            "item and fluid usage combined");
        equal(0, data.items.insertable(iron, 1, false), "capacity reduction is extract only");
        data.fluids.change(water, -1000);
        equal(0, data.fluids.types(), "empty types removed");
        equal(1, data.items.insertable(iron, 1, false), "capacity restored after extraction");

        for (int i = 0; i < 1000; i++) data.items.change(stack("item:variant:" + i), 1);
        equal(1001, data.items.types(), "no 63 type limit");
        NBTTagCompound before = save(data);
        data.items.insertable(iron, Long.MAX_VALUE, false);
        data.items.count(iron);
        check(before.equals(save(data)), "queries must not mutate storage");

        data.items.change(iron, Long.MAX_VALUE);
        equal(Long.MAX_VALUE, data.items.count(iron), "AE visible count saturates");
        equal(0, data.items.insertable(iron, 1, false), "removing infinite upgrade does not permit insertion");
        equal(Long.MAX_VALUE, data.items.insertable(iron, 1, true), "infinite mode has no byte limit");
        MEStorageData restored = empty();
        restored.readFromNBT(save(data));
        check(
            entries(save(data)).equals(entries(save(restored))),
            "NBT round trip preserves all keys and unbounded counts");
        check(
            data.getUsedBytes()
                .equals(restored.getUsedBytes()),
            "usage rebuilt on load");
        restored.items.change(stack("item:iron"), -Long.MAX_VALUE);
        equal(7, restored.items.count(iron), "amount beyond Long.MAX_VALUE survives restart and extraction");
        restored.items.change(iron, -7);
        equal(0, restored.items.count(iron), "full extraction");
        equal(1000, restored.items.types(), "removes only extracted type");
        check(
            restored.getUsedBytes()
                .equals(BigInteger.valueOf(1000)),
            "exact byte accounting after extraction");
        restored.readFromNBT(save(data));
        restored.readFromNBT(save(data));
        check(
            restored.getUsedBytes()
                .equals(data.getUsedBytes()),
            "reload does not accumulate usage");

        MEStorageData missing = empty();
        missing.items.change(stack("missing:temporarily_disabled_mod"), 5);
        NBTTagCompound missingTag = save(missing);
        MEStorageData missingReloaded = empty();
        missingReloaded.readFromNBT(missingTag);
        check(save(missingReloaded).equals(missingTag), "unknown item entries preserved");
        equal(0, missingReloaded.items.insertable(iron, Long.MAX_VALUE, true), "unknown entries block new writes");
        System.out
            .println("ME storage tests passed: shared capacity, >63 types, overflow, downgrade, NBT, missing items.");
    }

    private static MEStorageData empty() {
        return new MEStorageData("test", type(8), type(1000));
    }

    private static NBTTagCompound save(MEStorageData data) {
        NBTTagCompound tag = new NBTTagCompound();
        data.writeToNBT(tag);
        return tag;
    }

    private static Map<String, String> entries(NBTTagCompound tag) {
        Map<String, String> entries = new TreeMap<>();
        for (String channel : new String[] { "items", "fluids" }) {
            var list = tag.getTagList(channel, 10);
            for (int i = 0; i < list.tagCount(); i++) {
                var entry = list.getCompoundTagAt(i);
                entries.put(
                    channel + entry.getCompoundTag("key")
                        .getString("fixtureKey"),
                    entry.getString("amount"));
            }
        }
        return entries;
    }

    private static void equal(long expected, long actual, String message) {
        check(expected == actual, message + ": expected " + expected + ", got " + actual);
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static IAEStackType<?> type(int density) {
        return new FixtureType(density);
    }

    private static IAEStack<?> stack(String key) {
        return new FixtureStack(key);
    }

    /**
     * Plain classes instead of java.lang.reflect.Proxy: a proxy resolves every type in the interface signatures
     * (fastutil, client classes, ...) which are not all present on the unit test classpath.
     */
    private static final class FixtureType implements IAEStackType<FixtureStack> {

        private final int density;

        private FixtureType(int density) {
            this.density = density;
        }

        @Override
        public int getAmountPerByte() {
            return density;
        }

        @Override
        public FixtureStack loadStackFromNBT(NBTTagCompound tag) {
            String key = tag.getString("fixtureKey");
            return key.startsWith("missing:") ? null : new FixtureStack(key);
        }

        @Override
        public String getId() {
            throw unsupported();
        }

        @Override
        public String getDisplayName() {
            throw unsupported();
        }

        @Override
        public String getDisplayUnit() {
            throw unsupported();
        }

        @Override
        public FixtureStack loadStackFromByte(ByteBuf buffer) {
            throw unsupported();
        }

        @Override
        public IItemList<FixtureStack> createList() {
            throw unsupported();
        }

        @Override
        public int getAmountPerUnit() {
            throw unsupported();
        }

        @Override
        public boolean isContainerItemForType(ItemStack container) {
            throw unsupported();
        }

        @Override
        public FixtureStack getStackFromContainerItem(ItemStack container) {
            throw unsupported();
        }

        @Override
        public FixtureStack convertStackFromItem(ItemStack item) {
            throw unsupported();
        }

        @Override
        public long getContainerItemCapacity(ItemStack container, FixtureStack stack) {
            throw unsupported();
        }

        @Override
        public ObjectLongPair<ItemStack> drainStackFromContainer(ItemStack container, FixtureStack stack) {
            throw unsupported();
        }

        @Override
        public ItemStack clearFilledContainer(ItemStack container) {
            throw unsupported();
        }

        @Override
        public ObjectLongPair<ItemStack> fillContainer(ItemStack container, FixtureStack stack) {
            throw unsupported();
        }

        @Override
        public ResourceLocation getButtonTexture() {
            throw unsupported();
        }

        @Override
        public IIcon getButtonIcon() {
            throw unsupported();
        }

        @Override
        public FixtureStack getTestStack() {
            throw unsupported();
        }
    }

    private static final class FixtureStack implements IAEStack<FixtureStack> {

        private final String key;
        private long count = 1;

        private FixtureStack(String key) {
            this.key = key;
        }

        @Override
        public FixtureStack copy() {
            return new FixtureStack(key).setStackSize(count);
        }

        @Override
        public FixtureStack setStackSize(long size) {
            count = size;
            return this;
        }

        @Override
        public long getStackSize() {
            return count;
        }

        @Override
        public int hashCode() {
            return key.hashCode();
        }

        @Override
        public boolean equals(Object other) {
            return other instanceof FixtureStack stack && key.equals(stack.key);
        }

        @Override
        public void writeToNBT(NBTTagCompound tag) {
            tag.setString("fixtureKey", key);
        }

        @Override
        public String toString() {
            return key;
        }

        @Override
        public void add(FixtureStack other) {
            throw unsupported();
        }

        @Override
        public long getCountRequestable() {
            throw unsupported();
        }

        @Override
        public FixtureStack setCountRequestable(long count) {
            throw unsupported();
        }

        @Override
        public boolean isCraftable() {
            throw unsupported();
        }

        @Override
        public FixtureStack setCraftable(boolean craftable) {
            throw unsupported();
        }

        @Override
        public FixtureStack reset() {
            throw unsupported();
        }

        @Override
        public boolean isMeaningful() {
            throw unsupported();
        }

        @Override
        public void incStackSize(long amount) {
            throw unsupported();
        }

        @Override
        public void decStackSize(long amount) {
            throw unsupported();
        }

        @Override
        public void incCountRequestable(long amount) {
            throw unsupported();
        }

        @Override
        public void decCountRequestable(long amount) {
            throw unsupported();
        }

        @Override
        public void writeToPacket(ByteBuf buffer) {
            throw unsupported();
        }

        @Override
        public boolean fuzzyComparison(Object other, FuzzyMode mode) {
            throw unsupported();
        }

        @Override
        public FixtureStack empty() {
            throw unsupported();
        }

        @Override
        public IAETagCompound getTagCompound() {
            throw unsupported();
        }

        @Override
        public boolean isItem() {
            throw unsupported();
        }

        @Override
        public boolean isFluid() {
            throw unsupported();
        }

        @Override
        public StorageChannel getChannel() {
            throw unsupported();
        }

        @Override
        public String getLocalizedName() {
            throw unsupported();
        }

        @Override
        public boolean isSameType(FixtureStack other) {
            throw unsupported();
        }

        @Override
        public boolean isSameType(Object other) {
            throw unsupported();
        }

        @Override
        public String getUnlocalizedName() {
            throw unsupported();
        }

        @Override
        public String getDisplayName() {
            throw unsupported();
        }

        @Override
        public String getModId() {
            throw unsupported();
        }

        @Override
        public void setTagCompound(NBTTagCompound tag) {
            throw unsupported();
        }

        @Override
        public boolean hasTagCompound() {
            throw unsupported();
        }

        @Override
        public ItemStack getItemStackForNEI() {
            throw unsupported();
        }

        @Override
        public void drawInGui(Minecraft mc, int x, int y) {
            throw unsupported();
        }

        @Override
        public void drawOverlayInGui(Minecraft mc, int x, int y, boolean a, boolean b, boolean c, boolean d) {
            throw unsupported();
        }

        @Override
        public void drawOnBlockFace(World world) {
            throw unsupported();
        }

        @Override
        public int getAmountPerUnit() {
            throw unsupported();
        }

        @Override
        public IAEStackType<FixtureStack> getStackType() {
            throw unsupported();
        }
    }

    private static UnsupportedOperationException unsupported() {
        return new UnsupportedOperationException("not used by MEStorageData");
    }
}
