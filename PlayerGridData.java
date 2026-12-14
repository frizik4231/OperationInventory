package ua.operationinventory.inventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/** Persistent server-owned grid storage, serialized in the player's persistent NBT. */
public final class PlayerGridData {
    private static final String ROOT = "OperationInventory";
    private static final String GEAR_ROOT = "OperationInventoryGear";
    private static final TagKey<Item> VESTS = TagKey.create(Registries.ITEM, new ResourceLocation("operationinventory", "container_vests"));
    private static final TagKey<Item> PANTS = TagKey.create(Registries.ITEM, new ResourceLocation("operationinventory", "container_pants"));
    private static final TagKey<Item> BACKPACKS = TagKey.create(Registries.ITEM, new ResourceLocation("operationinventory", "backpacks"));
    private PlayerGridData() {}
    public static CompoundTag root(ServerPlayer player) {
        CompoundTag data=player.getPersistentData();
        if(!data.contains(ROOT, Tag.TAG_COMPOUND)) data.put(ROOT,new CompoundTag());
        return data.getCompound(ROOT);
    }
    /**
     * Uses the actual equipped gear stack as storage when that item is included in
     * the matching OperationInventory item tag. Until gear is equipped, the
     * legacy player-side compartment remains available and is migrated on first use.
     * Backpack adapter: offhand item, allowing compatibility without a hard Curios dependency.
     */
    public static ListTag list(ServerPlayer player, ContainerType type) {
        ItemStack gear = gearStack(player, type);
        if (gear != null && !gear.isEmpty()) {
            CompoundTag gearRoot = gear.getOrCreateTagElement(GEAR_ROOT);
            String key = "grid_" + type.id;
            if (!gearRoot.contains(key, Tag.TAG_LIST)) {
                ListTag legacy = root(player).getList(type.id, Tag.TAG_COMPOUND);
                gearRoot.put(key, legacy.copy());
                root(player).remove(type.id);
            }
            return gearRoot.getList(key, Tag.TAG_COMPOUND);
        }
        CompoundTag root = root(player);
        if (!root.contains(type.id, Tag.TAG_LIST)) root.put(type.id, new ListTag());
        return root.getList(type.id, Tag.TAG_COMPOUND);
    }

    private static ItemStack gearStack(ServerPlayer player, ContainerType type) {
        ItemStack candidate = switch (type) {
            case VEST -> player.getInventory().armor.get(2); // chest slot
            case PANTS -> player.getInventory().armor.get(1); // legs slot
            case BACKPACK -> player.getOffhandItem();          // optional-slot adapter
        };
        if (candidate.isEmpty()) return null;
        TagKey<Item> required = switch (type) {
            case VEST -> VESTS;
            case PANTS -> PANTS;
            case BACKPACK -> BACKPACKS;
        };
        return candidate.is(required) ? candidate : null;
    }
    public static boolean putFromPlayer(ServerPlayer player, ContainerType type, int slot, int x, int y) {
        if(slot<0 || slot>=36) return false;
        ItemStack stack=player.getInventory().getItem(slot);
        if (stack.isEmpty() || stack.getCount() < 1 || stack.getCount() > stack.getMaxStackSize()) return false;
        if (list(player,type).size() >= type.columns * type.rows) return false;
        int[] size=Footprints.of(stack); ListTag items=list(player,type);
        if(x<0 || y<0) { boolean found=false; for(int yy=0;yy<type.rows&&!found;yy++) for(int xx=0;xx<type.columns&&!found;xx++) if(canPlace(items,type,size[0],size[1],xx,yy,-1)){x=xx;y=yy;found=true;} if(!found)return false; }
        if(!canPlace(items,type,size[0],size[1],x,y,-1)) return false;
        CompoundTag entry=new CompoundTag(); entry.putInt("x",x); entry.putInt("y",y); entry.put("stack",stack.save(new CompoundTag()));
        list(player,type).add(entry); player.getInventory().setItem(slot,ItemStack.EMPTY); return true;
    }
    public static boolean move(ServerPlayer player, ContainerType type, int index, int x, int y) {
        ListTag list=list(player,type); if(index<0 || index>=list.size()) return false;
        CompoundTag entry=list.getCompound(index);
        ItemStack stack = ItemStack.of(entry.getCompound("stack"));
        if (stack.isEmpty()) return false;
        int[] size=Footprints.of(stack);
        if(!canPlace(list,type,size[0],size[1],x,y,index)) return false;
        entry.putInt("x",x); entry.putInt("y",y); return true;
    }
    public static boolean takeToPlayer(ServerPlayer player, ContainerType type, int index, int slot) {
        ListTag list=list(player,type); if(index<0 || index>=list.size() || slot<0 || slot>=36) return false;
        if(!player.getInventory().getItem(slot).isEmpty()) return false;
        CompoundTag entry=list.getCompound(index);
        ItemStack stored = ItemStack.of(entry.getCompound("stack"));
        if (stored.isEmpty() || stored.getCount() > stored.getMaxStackSize()) return false;
        player.getInventory().setItem(slot, stored);
        list.remove(index);
        return true;
    }
    public static boolean canPlace(ListTag list, ContainerType type, int w, int h, int x, int y, int ignored) {
        if(x<0 || y<0 || x+w>type.columns || y+h>type.rows) return false;
        for(int i=0;i<list.size();i++) { if(i==ignored) continue; CompoundTag e=list.getCompound(i); int[] s=Footprints.of(ItemStack.of(e.getCompound("stack")));
            if(x<e.getInt("x")+s[0] && x+w>e.getInt("x") && y<e.getInt("y")+s[1] && y+h>e.getInt("y")) return false; }
        return true;
    }
    /** Nearby dropped items (including ordinary death drops) are exposed as loot candidates. */
    public static boolean takeNearbyItem(ServerPlayer player, ContainerType type, int entityId) {
        if (entityId < 0) return false;
        var entity = player.level().getEntity(entityId);
        if (!(entity instanceof ItemEntity itemEntity) || !itemEntity.isAlive()
                || itemEntity.distanceToSqr(player) > 25.0D) return false;
        ItemStack stack = itemEntity.getItem();
        if (stack.isEmpty()) return false;
        ListTag items = list(player, type);
        int[] size = Footprints.of(stack);
        int placeX = -1, placeY = -1;
        outer: for (int y = 0; y < type.rows; y++) {
            for (int x = 0; x < type.columns; x++) {
                if (canPlace(items, type, size[0], size[1], x, y, -1)) {
                    placeX = x; placeY = y; break outer;
                }
            }
        }
        if (placeX < 0) return false;
        CompoundTag entry = new CompoundTag();
        entry.putInt("x", placeX); entry.putInt("y", placeY);
        entry.put("stack", stack.save(new CompoundTag()));
        items.add(entry);
        itemEntity.discard();
        return true;
    }

    public static CompoundTag snapshot(ServerPlayer player) {
        CompoundTag result = root(player).copy();
        for (ContainerType type : ContainerType.values()) result.put(type.id, list(player, type).copy());
        ListTag nearby = new ListTag();
        for (ItemEntity item : player.level().getEntitiesOfClass(ItemEntity.class,
                player.getBoundingBox().inflate(5.0D), e -> e.isAlive() && !e.getItem().isEmpty())) {
            CompoundTag entry = new CompoundTag();
            entry.putInt("entity", item.getId());
            entry.put("stack", item.getItem().save(new CompoundTag()));
            nearby.add(entry);
            if (nearby.size() >= 24) break;
        }
        result.put("nearby", nearby);
        return result;
    }
}
