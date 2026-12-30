package com.pyding.trove.old;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveOfWonders;
import com.pyding.trove.block.TroveChestBlock;
import com.pyding.trove.block.TroveChestBlockEntity;
import com.pyding.trove.mc.AttributeModifier;
import com.pyding.trove.mc.BlockPos;
import com.pyding.trove.mc.BlockState;
import com.pyding.trove.mc.ChatFormatting;
import com.pyding.trove.mc.Component;
import com.pyding.trove.mc.Direction;
import com.pyding.trove.mc.EquipmentSlot;
import com.pyding.trove.mc.ItemStack;
import com.pyding.trove.mc.MutableComponent;
import com.pyding.trove.mc.SoundEvent;
import com.pyding.trove.mc.SoundSource;
import com.pyding.trove.mc.TranslatableComponent;
import com.pyding.trove.mc.Vec3;
import com.pyding.trove.shim.Stacks;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockHugeMushroom;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.AbstractSkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemEnchantedBook;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemShield;
import net.minecraft.item.ItemSkull;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionType;
import net.minecraft.potion.PotionUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.util.text.translation.I18n;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldType;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@SuppressWarnings("deprecation")
public final class V {
    public static final net.minecraft.item.ItemStack NOTHING = net.minecraft.item.ItemStack.EMPTY;
    private static final Map<String, String> SOUNDS = Flat.read("sounds");
    private static final Map<String, String> ENTITIES = Map.of("zombified_piglin", "zombie_pigman", "evoker", "evocation_illager", "vindicator", "vindication_illager",
            "illusioner", "illusion_illager", "iron_golem", "villager_golem", "snow_golem", "snowman");
    private static final Map<String, String> REPLACED = Map.of("drowned", "zombie");
    private static final Map<String, String> ATTRIBUTES = Map.of("generic.attackDamage", "attack_damage", "generic.attackSpeed", "attack_speed", "generic.armor", "armor",
            "generic.armorToughness", "armor_toughness", "generic.knockbackResistance", "knockback_resistance", "generic.maxHealth", "max_health", "generic.movementSpeed", "movement_speed", "generic.luck", "luck");
    private static final List<String> FAVOURITES = List.of("sharpness", "protection", "power");
    private static final Item[] HELMETS = {Items.IRON_HELMET, Items.GOLDEN_HELMET, Items.CHAINMAIL_HELMET}, WEAPONS = {Items.IRON_SWORD, Items.IRON_AXE, Items.GOLDEN_SWORD, Items.STONE_SWORD};

    public static boolean isEmpty(net.minecraft.item.ItemStack stack) {
        return stack == null || stack.isEmpty();
    }

    public static net.minecraft.item.ItemStack load(NBTTagCompound tag) {
        return new net.minecraft.item.ItemStack(tag);
    }

    public static int count(net.minecraft.item.ItemStack stack) {
        return stack.getCount();
    }

    public static void setCount(net.minecraft.item.ItemStack stack, int count) {
        stack.setCount(count);
    }

    public static boolean same(net.minecraft.item.ItemStack a, net.minecraft.item.ItemStack b) {
        return net.minecraft.item.ItemStack.areItemsEqual(a, b) && net.minecraft.item.ItemStack.areItemStackTagsEqual(a, b);
    }

    public static String translate(String key) {
        return I18n.canTranslate(key) ? I18n.translateToLocal(key) : I18n.translateToFallback(key);
    }

    public static ITextComponent text(Component part) {
        ITextComponent out = part instanceof TranslatableComponent t
                ? new TextComponentTranslation(t.key, Arrays.stream(t.args).map(a -> a instanceof Component c ? text(c) : a).toArray()) : new TextComponentString(part.getString());
        if (part instanceof MutableComponent m && m.style().color() != null) {
            for (ChatFormatting format : ChatFormatting.values()) if (format.rgb == m.style().color().rgb()) out.getStyle().setColor(TextFormatting.valueOf(format.name()));
        }
        return out;
    }

    public static List<Stacks.Entry> attributes(net.minecraft.item.ItemStack stack) {
        List<Stacks.Entry> out = new ArrayList<>();
        if (isEmpty(stack)) return out;
        for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
            stack.getAttributeModifiers(slot).entries().forEach(e -> out.add(new Stacks.Entry(new Stacks.Holder(ATTRIBUTES.getOrDefault(e.getKey(), e.getKey())),
                    new Stacks.Modifier(e.getValue().getAmount(), AttributeModifier.Operation.values()[e.getValue().getOperation()]), new Stacks.SlotGroup(EquipmentSlot.valueOf(slot.name())))));
        }
        return out;
    }

    public static Iterable<Item> items() {
        return Item.REGISTRY;
    }

    public static String id(Item item) {
        return String.valueOf(item.getRegistryName());
    }

    public static Item item(String name) {
        return name.equals(name.toLowerCase(java.util.Locale.ROOT)) ? Item.REGISTRY.getObject(new ResourceLocation(name)) : null;
    }

    public static List<String> ores(net.minecraft.item.ItemStack stack) {
        List<String> names = new ArrayList<>();
        if (!isEmpty(stack)) for (int id : OreDictionary.getOreIDs(stack)) names.add(OreDictionary.getOreName(id));
        return names;
    }

    public static String[] oreNames() {
        return OreDictionary.getOreNames();
    }

    public static List<ItemStack> oreStacks(String name) {
        List<ItemStack> out = new ArrayList<>();
        for (net.minecraft.item.ItemStack stack : OreDictionary.getOres(name)) {
            if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE) out.add(new ItemStack(stack.getItem()));
            else out.add(ItemStack.of(stack.copy()));
        }
        return out;
    }

    public static NBTTagCompound parseTag(String text) {
        try {
            return JsonToNBT.getTagFromJson(text);
        } catch (NBTException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    public static void potion(ItemStack stack, String name) {
        PotionUtils.addPotionToItemStack(stack.raw(), PotionType.getPotionTypeForName(name));
    }

    public static boolean enchant(ItemStack stack, String id, int level) {
        Enchantment enchantment = Enchantment.getEnchantmentByLocation(id.replace("sweeping_edge", "sweeping"));
        if (enchantment == null) return false;
        if (stack.getItem() == Items.ENCHANTED_BOOK) ItemEnchantedBook.addEnchantment(stack.raw(), new EnchantmentData(enchantment, level));
        else stack.raw().addEnchantment(enchantment, level);
        return true;
    }

    public static int enchantability(ItemStack stack) {
        return stack.getItem().getItemEnchantability(stack.raw());
    }

    public static ItemStack enchantRandomly(Random random, ItemStack stack, int level) {
        return ItemStack.of(EnchantmentHelper.addRandomEnchantment(random, stack.raw(), level, false));
    }

    public static void exceed(ItemStack stack, Random random) {
        Map<Enchantment, Integer> present = EnchantmentHelper.getEnchantments(stack.raw());
        Enchantment chosen = null;
        for (String name : FAVOURITES) {
            Enchantment candidate = Enchantment.getEnchantmentByLocation(name);
            if (chosen == null && candidate.canApply(stack.raw()) && (present.containsKey(candidate) || present.keySet().stream().allMatch(candidate::isCompatibleWith))) chosen = candidate;
        }
        if (chosen == null) {
            List<Enchantment> options = new ArrayList<>(present.keySet().stream().filter(e -> e.getMaxLevel() > 1).toList());
            if (options.isEmpty()) for (Enchantment e : Enchantment.REGISTRY) {
                if (!e.isTreasureEnchantment() && !e.isCurse() && e.getMaxLevel() > 1 && e.canApply(stack.raw()) && present.keySet().stream().allMatch(e::isCompatibleWith)) options.add(e);
            }
            if (options.isEmpty()) return;
            chosen = options.get(random.nextInt(options.size()));
        }
        present.put(chosen, chosen.getMaxLevel() + 1);
        EnchantmentHelper.setEnchantments(present, stack.raw());
    }

    public static float tierDamage(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ItemSword sword) return sword.getAttackDamage();
        String material = item instanceof ItemTool tool ? tool.getToolMaterialName() : item instanceof ItemHoe hoe ? hoe.getMaterialName() : null;
        for (Item.ToolMaterial known : Item.ToolMaterial.values()) if (known.name().equals(material)) return known.getAttackDamage();
        return -1;
    }

    public static String bookName(ItemStack stack) {
        if (stack.getItem() != Items.ENCHANTED_BOOK) return null;
        NBTTagList list = ItemEnchantedBook.getEnchantments(stack.raw());
        if (list.tagCount() == 0) return null;
        Enchantment enchantment = Enchantment.getEnchantmentByID(list.getCompoundTagAt(0).getShort("id"));
        return enchantment == null ? null : enchantment.getTranslatedName(list.getCompoundTagAt(0).getShort("lvl"));
    }

    public static boolean isShield(Item item) {
        return item instanceof ItemShield;
    }

    public static EquipmentSlot armorSlot(net.minecraft.item.ItemStack stack) {
        EntityEquipmentSlot slot = EntityLiving.getSlotForItemStack(stack);
        return slot.getSlotType() != EntityEquipmentSlot.Type.ARMOR || stack.getItem() instanceof ItemSkull ? null : EquipmentSlot.valueOf(slot.name());
    }

    private static ResourceLocation entity(String id) {
        ResourceLocation modern = new ResourceLocation(id);
        if (!modern.getNamespace().equals("minecraft")) return modern;
        String path = REPLACED.getOrDefault(modern.getPath(), modern.getPath());
        return new ResourceLocation(ENTITIES.getOrDefault(path, path));
    }

    public static boolean knowsEntity(String id) {
        return EntityList.isRegistered(entity(id));
    }

    public static String entityId(Entity entity) {
        ResourceLocation id = EntityList.getKey(entity);
        if (id == null) return "";
        for (Map.Entry<String, String> entry : ENTITIES.entrySet()) if (id.getNamespace().equals("minecraft") && entry.getValue().equals(id.getPath())) return "minecraft:" + entry.getKey();
        return id.toString();
    }

    public static EntityLiving create(String id, World world) {
        return EntityList.createEntityByIDFromName(entity(id), world) instanceof EntityLiving mob ? mob : null;
    }

    public static void finalizeSpawn(EntityLiving mob, String id) {
        mob.onInitialSpawn(mob.world.getDifficultyForLocation(new net.minecraft.util.math.BlockPos(mob)), null);
    }

    public static void target(EntityLiving mob, EntityPlayer player) {
        mob.setAttackTarget(player);
    }

    public static void glow(Entity entity) {
        entity.setGlowing(true);
    }

    private static void effect(EntityLiving mob, Potion potion) {
        mob.addPotionEffect(new PotionEffect(potion, Integer.MAX_VALUE, 0, false, false));
    }

    public static void fireproof(EntityLiving mob) {
        effect(mob, MobEffects.FIRE_RESISTANCE);
    }

    public static void waterproof(EntityLiving mob) {
        effect(mob, MobEffects.WATER_BREATHING);
    }

    public static void equipGladiator(EntityLiving mob, Random random) {
        if (!(mob instanceof EntityZombie) && !(mob instanceof AbstractSkeleton)) return;
        if (mob.getItemStackFromSlot(EntityEquipmentSlot.HEAD).isEmpty()) equip(mob, EntityEquipmentSlot.HEAD, HELMETS[random.nextInt(HELMETS.length)]);
        if (mob instanceof EntityZombie && mob.getHeldItemMainhand().isEmpty()) equip(mob, EntityEquipmentSlot.MAINHAND, WEAPONS[random.nextInt(WEAPONS.length)]);
    }

    private static void equip(EntityLiving mob, EntityEquipmentSlot slot, Item item) {
        mob.setItemStackToSlot(slot, new net.minecraft.item.ItemStack(item));
        mob.setDropChance(slot, 0);
    }

    public static void dismount(Entity entity) {
        entity.dismountRidingEntity();
    }

    public static boolean alive(Entity entity) {
        return entity.isEntityAlive();
    }

    public static World world(Entity entity) {
        return entity.world;
    }

    public static List<EntityPlayerMP> players() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        return server == null || server.getPlayerList() == null ? List.of() : List.copyOf(server.getPlayerList().getPlayers());
    }

    public static void onServer(EntityPlayerMP player, Runnable task) {
        player.getServerWorld().addScheduledTask(task);
    }

    public static void actionBar(EntityPlayerMP player, Component text) {
        player.sendStatusMessage(text(text), true);
    }

    public static void give(EntityPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        net.minecraft.item.ItemStack raw = stack.raw();
        boolean all = player.inventory.addItemStackToInventory(raw);
        if (!all || !raw.isEmpty()) {
            EntityItem dropped = player.dropItem(raw, false);
            if (dropped != null) {
                dropped.setNoPickupDelay();
                dropped.setOwner(player.getName());
            }
        }
        player.inventoryContainer.detectAndSendChanges();
    }

    public static void shrinkHeld(EntityPlayer player) {
        player.getHeldItem(EnumHand.MAIN_HAND).shrink(1);
    }

    public static net.minecraft.util.math.BlockPos pos(BlockPos pos) {
        return new net.minecraft.util.math.BlockPos(pos.getX(), pos.getY(), pos.getZ());
    }

    public static BlockPos pos(net.minecraft.util.math.BlockPos pos) {
        return new BlockPos(pos.getX(), pos.getY(), pos.getZ());
    }

    public static boolean loaded(World world, BlockPos pos) {
        return world.isBlockLoaded(pos(pos));
    }

    public static TileEntity tile(World world, BlockPos pos) {
        return world.getTileEntity(pos(pos));
    }

    public static boolean peaceful(World world) {
        return world.getDifficulty() == EnumDifficulty.PEACEFUL;
    }

    public static boolean isFlat(World world) {
        return world.getWorldType() == WorldType.FLAT;
    }

    public static boolean solid(World world, BlockPos pos) {
        return world.getBlockState(pos(pos)).getCollisionBoundingBox(world, pos(pos)) != null;
    }

    public static boolean fits(World world, EntityLiving mob, BlockPos pos, Vec3 spot) {
        AxisAlignedBB box = new AxisAlignedBB(spot.x - mob.width / 2, spot.y, spot.z - mob.width / 2, spot.x + mob.width / 2, spot.y + mob.height, spot.z + mob.width / 2);
        return (mob.isImmuneToFire() || world.getBlockState(pos(pos)).getMaterial() != Material.LAVA) && world.getCollisionBoxes(null, box).isEmpty();
    }

    public static boolean clear(World world, Vec3 from, Vec3 to) {
        return world.rayTraceBlocks(new Vec3d(from.x, from.y, from.z), new Vec3d(to.x, to.y, to.z), false, true, false) == null;
    }

    public static EntityItem itemEntity(World world, double x, double y, double z, ItemStack stack) {
        EntityItem item = new EntityItem(world, x, y, z, stack.raw());
        item.setDefaultPickupDelay();
        return item;
    }

    public static boolean spawn(World world, Entity entity) {
        return world.spawnEntity(entity);
    }

    public static void particles(World world, String name, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
        EnumParticleTypes type = switch (name) {
            case "totem" -> EnumParticleTypes.TOTEM;
            case "portal" -> EnumParticleTypes.PORTAL;
            default -> EnumParticleTypes.EXPLOSION_NORMAL;
        };
        if (world instanceof WorldServer server) server.spawnParticle(type, x, y, z, count, dx, dy, dz, speed);
    }

    static ResourceLocation soundName(SoundEvent sound) {
        String name = SOUNDS.get(sound.name());
        if (name == null) TroveOfWonders.LOGGER.warn("Unknown sound {}", sound.name());
        return new ResourceLocation(name == null ? "ui.button.click" : name);
    }

    public static void sound(World world, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch) {
        net.minecraft.util.SoundEvent event = net.minecraft.util.SoundEvent.REGISTRY.getObject(soundName(sound));
        if (event != null) world.playSound(null, x, y, z, event, SoundCategory.valueOf(source.name()), volume, pitch);
    }

    public static void place(World world, BlockPos pos, BlockState state) {
        Placed placed = Placed.of(state);
        Block block = Block.REGISTRY.getObject(new ResourceLocation(placed.name()));
        world.setBlockState(pos(pos), block.getStateFromMeta(placed.meta()), 2 | 16);
    }

    public static void placeChest(World world, BlockPos pos, ChestType type, Direction facing, int radius) {
        world.setBlockState(pos(pos), ModRegistry.CHESTS.get(type).get().getDefaultState().withProperty(TroveChestBlock.FACING, EnumFacing.valueOf(facing.name())).withProperty(TroveChestBlock.SEALED, true), 2 | 16);
        if (tile(world, pos) instanceof TroveChestBlockEntity chest) chest.guardians().arm(radius);
    }

    public static boolean replaceable(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos(pos));
        return state.getMaterial().isReplaceable() || state.getMaterial().isLiquid() || plant(state.getBlock());
    }

    private static boolean plant(Block block) {
        return block instanceof BlockLog || block instanceof BlockLeaves || block instanceof BlockVine || block instanceof BlockBush || block instanceof BlockHugeMushroom;
    }

    public static void clearPlants(World world, int x, int y, int z) {
        for (int top = Math.max(y, world.getHeight(x, z)) + 1; top >= y - 1; top--) {
            net.minecraft.util.math.BlockPos pos = new net.minecraft.util.math.BlockPos(x, top, z);
            if (plant(world.getBlockState(pos).getBlock())) world.setBlockToAir(pos);
        }
    }

    public static void fillVanilla(IInventory chest, String name, Random random) {
        WorldServer world = (WorldServer) ((TileEntity) chest).getWorld();
        String table = switch (name) {
            case "bastion_other" -> "nether_bridge";
            default -> name;
        };
        world.getLootTableManager().getLootTableFromLocation(new ResourceLocation("chests/" + table)).fillInventory(chest, random, new LootContext.Builder(world).build());
    }

    private V() {}
}
