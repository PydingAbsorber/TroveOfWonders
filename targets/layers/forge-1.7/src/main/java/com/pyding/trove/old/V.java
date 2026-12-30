package com.pyding.trove.old;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.Platform;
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
import com.pyding.trove.network.HudPayload;
import com.pyding.trove.shim.Stacks;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBush;
import net.minecraft.block.BlockHugeMushroom;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockVine;
import net.minecraft.block.material.Material;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentData;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.server.MinecraftServer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.StatCollector;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.WorldType;
import net.minecraftforge.common.ChestGenHooks;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Queue;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ConcurrentLinkedQueue;

@SuppressWarnings("unchecked")
public final class V {
    public static final net.minecraft.item.ItemStack NOTHING = null;
    private static final String GLOW = "TroveGlow";
    private static final Map<String, String> SOUNDS = Flat.read("sounds");
    private static final Map<String, String> ENTITIES = Map.ofEntries(Map.entry("husk", "Zombie"), Map.entry("drowned", "Zombie"), Map.entry("zombie_villager", "Zombie"), Map.entry("vindicator", "Zombie"),
            Map.entry("guardian", "Skeleton"), Map.entry("wither_skeleton", "Skeleton"), Map.entry("pillager", "Skeleton"), Map.entry("evoker", "Witch"), Map.entry("vex", "Silverfish"),
            Map.entry("zombified_piglin", "PigZombie"), Map.entry("magma_cube", "LavaSlime"), Map.entry("cave_spider", "CaveSpider"), Map.entry("iron_golem", "VillagerGolem"));
    private static final Set<String> PLAIN = Set.of("zombie", "skeleton", "witch", "blaze", "spider", "creeper", "slime", "enderman", "silverfish", "ghast", "squid");
    private static final Map<String, String> CHESTS = Map.of("desert_pyramid", ChestGenHooks.PYRAMID_DESERT_CHEST, "stronghold_library", ChestGenHooks.STRONGHOLD_LIBRARY, "abandoned_mineshaft", ChestGenHooks.MINESHAFT_CORRIDOR);
    private static final Map<String, Integer> POTIONS = Map.ofEntries(Map.entry("regeneration", 8193), Map.entry("swiftness", 8194), Map.entry("fire_resistance", 8195), Map.entry("poison", 8196), Map.entry("healing", 8197),
            Map.entry("night_vision", 8198), Map.entry("weakness", 8200), Map.entry("strength", 8201), Map.entry("slowness", 8202), Map.entry("harming", 8204), Map.entry("water_breathing", 8205), Map.entry("invisibility", 8206));
    private static final Map<String, Enchantment> ENCHANTMENTS = Map.ofEntries(Map.entry("protection", Enchantment.protection), Map.entry("fire_protection", Enchantment.fireProtection), Map.entry("feather_falling", Enchantment.featherFalling),
            Map.entry("blast_protection", Enchantment.blastProtection), Map.entry("projectile_protection", Enchantment.projectileProtection), Map.entry("respiration", Enchantment.respiration), Map.entry("aqua_affinity", Enchantment.aquaAffinity),
            Map.entry("thorns", Enchantment.thorns), Map.entry("sharpness", Enchantment.sharpness), Map.entry("smite", Enchantment.smite), Map.entry("bane_of_arthropods", Enchantment.baneOfArthropods), Map.entry("knockback", Enchantment.knockback),
            Map.entry("fire_aspect", Enchantment.fireAspect), Map.entry("looting", Enchantment.looting), Map.entry("efficiency", Enchantment.efficiency), Map.entry("silk_touch", Enchantment.silkTouch), Map.entry("unbreaking", Enchantment.unbreaking),
            Map.entry("fortune", Enchantment.fortune), Map.entry("power", Enchantment.power), Map.entry("punch", Enchantment.punch), Map.entry("flame", Enchantment.flame), Map.entry("infinity", Enchantment.infinity),
            Map.entry("luck_of_the_sea", Enchantment.field_151370_z), Map.entry("lure", Enchantment.field_151369_A));
    private static final List<Enchantment> FAVOURITES = List.of(Enchantment.sharpness, Enchantment.protection, Enchantment.power);
    private static final Item[] HELMETS = {Items.iron_helmet, Items.golden_helmet, Items.chainmail_helmet}, WEAPONS = {Items.iron_sword, Items.iron_axe, Items.golden_sword, Items.stone_sword};
    private static final Queue<Runnable> TASKS = new ConcurrentLinkedQueue<>();
    private static final Set<String> MISSING = new HashSet<>();

    public static boolean isEmpty(net.minecraft.item.ItemStack stack) {
        return stack == null || stack.getItem() == null || stack.stackSize <= 0;
    }

    public static net.minecraft.item.ItemStack load(NBTTagCompound tag) {
        return net.minecraft.item.ItemStack.loadItemStackFromNBT(tag);
    }

    public static int count(net.minecraft.item.ItemStack stack) {
        return stack.stackSize;
    }

    public static void setCount(net.minecraft.item.ItemStack stack, int count) {
        stack.stackSize = count;
    }

    public static boolean same(net.minecraft.item.ItemStack a, net.minecraft.item.ItemStack b) {
        if (isEmpty(a) || isEmpty(b)) return isEmpty(a) == isEmpty(b);
        return a.isItemEqual(b) && net.minecraft.item.ItemStack.areItemStackTagsEqual(a, b);
    }

    public static String translate(String key) {
        return StatCollector.canTranslate(key) ? StatCollector.translateToLocal(key) : StatCollector.translateToFallback(key);
    }

    public static IChatComponent text(Component part) {
        IChatComponent out = part instanceof TranslatableComponent t
                ? new ChatComponentTranslation(t.key, Arrays.stream(t.args).map(a -> a instanceof Component c ? text(c) : a).toArray()) : new ChatComponentText(part.getString());
        if (part instanceof MutableComponent m && m.style().color() != null) {
            for (ChatFormatting format : ChatFormatting.values()) if (format.rgb == m.style().color().rgb()) out.getChatStyle().setColor(EnumChatFormatting.valueOf(format.name()));
        }
        return out;
    }

    private static Stacks.Entry attribute(String name, double amount, AttributeModifier.Operation operation, EquipmentSlot slot) {
        return new Stacks.Entry(new Stacks.Holder(name), new Stacks.Modifier(amount, operation), new Stacks.SlotGroup(slot));
    }

    public static List<Stacks.Entry> attributes(net.minecraft.item.ItemStack stack) {
        List<Stacks.Entry> out = new ArrayList<>();
        if (isEmpty(stack)) return out;
        Item item = stack.getItem();
        AttributeModifier.Operation add = AttributeModifier.Operation.values()[0];
        boolean weapon = item instanceof ItemSword || item instanceof ItemTool;
        for (Object entry : stack.getAttributeModifiers().entries()) {
            Map.Entry<String, net.minecraft.entity.ai.attributes.AttributeModifier> e = (Map.Entry<String, net.minecraft.entity.ai.attributes.AttributeModifier>) entry;
            boolean damage = e.getKey().equals("generic.attackDamage");
            StringBuilder name = new StringBuilder();
            for (char c : e.getKey().replace("generic.", "").toCharArray()) name.append(Character.isUpperCase(c) ? "_" + Character.toLowerCase(c) : String.valueOf(c));
            out.add(attribute(name.toString(), e.getValue().getAmount() - (damage && item instanceof ItemSword ? 1 : 0), AttributeModifier.Operation.values()[e.getValue().getOperation()], EquipmentSlot.MAINHAND));
        }
        if (weapon) out.add(attribute("attack_speed", -2.4, add, EquipmentSlot.MAINHAND));
        if (item instanceof ItemArmor armor) {
            EquipmentSlot slot = armorSlot(stack);
            out.add(attribute("armor", armor.damageReduceAmount, add, slot));
            if (armor.getArmorMaterial().getDurability(0) / 11 >= 33) out.add(attribute("armor_toughness", 2, add, slot));
        }
        return out;
    }

    public static Iterable<Item> items() {
        return Item.itemRegistry;
    }

    public static String id(Item item) {
        return String.valueOf(Item.itemRegistry.getNameForObject(item));
    }

    public static Item item(String name) {
        return (Item) Item.itemRegistry.getObject(name);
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
        for (net.minecraft.item.ItemStack stack : OreDictionary.getOres(name, false)) {
            if (stack == null || stack.getItem() == null) continue;
            if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE) out.add(new ItemStack(stack.getItem()));
            else out.add(ItemStack.of(stack.copy()));
        }
        return out;
    }

    public static NBTTagCompound parseTag(String text) {
        try {
            return (NBTTagCompound) JsonToNBT.func_150315_a(text);
        } catch (NBTException | ClassCastException e) {
            throw new IllegalArgumentException(e.getMessage(), e);
        }
    }

    public static void potion(ItemStack stack, String name) {
        String path = name.substring(name.indexOf(':') + 1);
        boolean strong = path.startsWith("strong_"), lasting = path.startsWith("long_");
        Integer base = POTIONS.get(strong ? path.substring(7) : lasting ? path.substring(5) : path);
        if (base != null && !stack.isEmpty()) stack.raw().setItemDamage(base | (strong ? 32 : 0) | (lasting ? 64 : 0));
    }

    public static boolean enchant(ItemStack stack, String id, int level) {
        Enchantment enchantment = ENCHANTMENTS.get(id.substring(id.indexOf(':') + 1));
        if (enchantment == null) return false;
        if (stack.getItem() == Items.enchanted_book) Items.enchanted_book.addEnchantment(stack.raw(), new EnchantmentData(enchantment, level));
        else stack.raw().addEnchantment(enchantment, level);
        return true;
    }

    public static int enchantability(ItemStack stack) {
        return stack.getItem().getItemEnchantability(stack.raw());
    }

    public static ItemStack enchantRandomly(Random random, ItemStack stack, int level) {
        return ItemStack.of(EnchantmentHelper.addRandomEnchantment(random, stack.raw(), level));
    }

    private static boolean suits(Enchantment enchantment, Collection<Integer> present) {
        return present.stream().allMatch(id -> enchantment.effectId == id || enchantment.canApplyTogether(Enchantment.enchantmentsList[id]) && Enchantment.enchantmentsList[id].canApplyTogether(enchantment));
    }

    public static void exceed(ItemStack stack, Random random) {
        Map<Integer, Integer> present = EnchantmentHelper.getEnchantments(stack.raw());
        Enchantment chosen = null;
        for (Enchantment candidate : FAVOURITES) {
            if (chosen == null && candidate.canApply(stack.raw()) && (present.containsKey(candidate.effectId) || suits(candidate, present.keySet()))) chosen = candidate;
        }
        if (chosen == null) {
            List<Enchantment> options = new ArrayList<>(present.keySet().stream().map(id -> Enchantment.enchantmentsList[id]).filter(e -> e.getMaxLevel() > 1).toList());
            if (options.isEmpty()) for (Enchantment e : Enchantment.enchantmentsList) {
                if (e != null && e.getMaxLevel() > 1 && e.canApply(stack.raw()) && suits(e, present.keySet())) options.add(e);
            }
            if (options.isEmpty()) return;
            chosen = options.get(random.nextInt(options.size()));
        }
        present.put(chosen.effectId, chosen.getMaxLevel() + 1);
        EnchantmentHelper.setEnchantments(present, stack.raw());
    }

    public static float tierDamage(ItemStack stack) {
        Item item = stack.getItem();
        if (item instanceof ItemSword sword) return sword.func_150931_i();
        if (item instanceof ItemTool tool) return tool.func_150913_i().getDamageVsEntity();
        if (item instanceof ItemHoe hoe) for (Item.ToolMaterial known : Item.ToolMaterial.values()) if (known.name().equals(hoe.getToolMaterialName())) return known.getDamageVsEntity();
        return -1;
    }

    public static String bookName(ItemStack stack) {
        if (stack.getItem() != Items.enchanted_book) return null;
        NBTTagList list = Items.enchanted_book.func_92110_g(stack.raw());
        if (list.tagCount() == 0) return null;
        Enchantment enchantment = Enchantment.enchantmentsList[list.getCompoundTagAt(0).getShort("id")];
        return enchantment == null ? null : enchantment.getTranslatedName(list.getCompoundTagAt(0).getShort("lvl"));
    }

    public static boolean isShield(Item item) {
        return false;
    }

    public static EquipmentSlot armorSlot(net.minecraft.item.ItemStack stack) {
        if (isEmpty(stack) || !(stack.getItem() instanceof ItemArmor armor)) return null;
        return switch (armor.armorType) {
            case 0 -> EquipmentSlot.HEAD;
            case 1 -> EquipmentSlot.CHEST;
            case 2 -> EquipmentSlot.LEGS;
            default -> EquipmentSlot.FEET;
        };
    }

    private static String entity(String id) {
        if (!id.startsWith("minecraft:")) return id.replace(':', '.');
        String path = id.substring(id.indexOf(':') + 1);
        return ENTITIES.getOrDefault(path, PLAIN.contains(path) ? Character.toUpperCase(path.charAt(0)) + path.substring(1) : "");
    }

    public static boolean knowsEntity(String id) {
        return EntityList.stringToClassMapping.containsKey(entity(id));
    }

    public static String entityId(Entity entity) {
        String name = EntityList.getEntityString(entity);
        if (name == null) return "";
        if (name.contains(".")) return name.replaceFirst("\\.", ":");
        return "minecraft:" + switch (name) {
            case "Zombie" -> ((EntityZombie) entity).isVillager() ? "zombie_villager" : "zombie";
            case "Skeleton" -> ((EntitySkeleton) entity).getSkeletonType() == 1 ? "wither_skeleton" : "skeleton";
            case "PigZombie" -> "zombified_piglin";
            case "LavaSlime" -> "magma_cube";
            case "CaveSpider" -> "cave_spider";
            default -> name.toLowerCase(Locale.ROOT);
        };
    }

    public static EntityLiving create(String id, World world) {
        return EntityList.createEntityByName(entity(id), world) instanceof EntityLiving mob ? mob : null;
    }

    public static void finalizeSpawn(EntityLiving mob, String id) {
        mob.onSpawnWithEgg(null);
        switch (id) {
            case "minecraft:wither_skeleton" -> {
                ((EntitySkeleton) mob).setSkeletonType(1);
                equip(mob, 0, Items.stone_sword);
            }
            case "minecraft:zombie_villager" -> ((EntityZombie) mob).setVillager(true);
            case "minecraft:vindicator" -> equip(mob, 0, Items.iron_axe);
            case "minecraft:husk" -> equip(mob, 4, Items.golden_helmet);
            default -> {}
        }
        if ((mob instanceof EntityZombie && !(mob instanceof EntityPigZombie) || mob instanceof EntitySkeleton) && mob.getEquipmentInSlot(4) == null) equip(mob, 4, Items.leather_helmet);
        if (mob instanceof EntityPigZombie) {
            NBTTagCompound tag = new NBTTagCompound();
            mob.writeToNBT(tag);
            tag.setShort("Anger", Short.MAX_VALUE);
            mob.readFromNBT(tag);
        }
    }

    public static void target(EntityLiving mob, EntityPlayer player) {
        mob.setAttackTarget(player);
        if (mob instanceof EntityCreature creature) creature.setTarget(player);
    }

    public static void glow(Entity entity) {
        entity.getEntityData().setBoolean(GLOW, true);
    }

    public static void sparkle(Entity entity) {
        if (entity.ticksExisted % 8 != 0 || !(entity.worldObj instanceof WorldServer world) || !entity.getEntityData().getBoolean(GLOW)) return;
        world.func_147487_a("fireworksSpark", entity.posX, entity.posY + entity.height + 0.4, entity.posZ, 2, 0.15, 0.25, 0.15, 0.01);
    }

    private static void effect(EntityLiving mob, Potion potion) {
        mob.addPotionEffect(new PotionEffect(potion.id, Integer.MAX_VALUE, 0, true));
    }

    public static void fireproof(EntityLiving mob) {
        effect(mob, Potion.fireResistance);
    }

    public static void waterproof(EntityLiving mob) {
        effect(mob, Potion.waterBreathing);
    }

    public static void equipGladiator(EntityLiving mob, Random random) {
        if (!(mob instanceof EntityZombie) && !(mob instanceof EntitySkeleton)) return;
        if (mob.getEquipmentInSlot(4) == null || mob.getEquipmentInSlot(4).getItem() == Items.leather_helmet) equip(mob, 4, HELMETS[random.nextInt(HELMETS.length)]);
        if (mob instanceof EntityZombie && mob.getHeldItem() == null) equip(mob, 0, WEAPONS[random.nextInt(WEAPONS.length)]);
    }

    private static void equip(EntityLiving mob, int slot, Item item) {
        mob.setCurrentItemOrArmor(slot, new net.minecraft.item.ItemStack(item));
        mob.setEquipmentDropChance(slot, 0);
    }

    public static void dismount(Entity entity) {
        if (entity.ridingEntity != null) entity.mountEntity(null);
    }

    public static boolean alive(Entity entity) {
        return entity.isEntityAlive();
    }

    public static World world(Entity entity) {
        return entity.worldObj;
    }

    public static List<EntityPlayerMP> players() {
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        return server == null || server.getConfigurationManager() == null ? List.of() : List.copyOf((List<EntityPlayerMP>) server.getConfigurationManager().playerEntityList);
    }

    public static void onServer(EntityPlayerMP player, Runnable task) {
        TASKS.add(task);
    }

    public static void runTasks() {
        for (Runnable task = TASKS.poll(); task != null; task = TASKS.poll()) {
            try {
                task.run();
            } catch (RuntimeException e) {
                TroveOfWonders.LOGGER.error("A queued task failed", e);
            }
        }
    }

    public static void actionBar(EntityPlayerMP player, Component text) {
        Platform.send(player, new HudPayload(IChatComponent.Serializer.func_150696_a(text(text)), HudPayload.ACTION_BAR));
    }

    public static void give(EntityPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        net.minecraft.item.ItemStack raw = stack.raw();
        boolean all = player.inventory.addItemStackToInventory(raw);
        if (!all || !isEmpty(raw)) {
            EntityItem dropped = player.dropPlayerItemWithRandomChoice(raw, false);
            if (dropped != null) {
                dropped.delayBeforeCanPickup = 0;
                dropped.func_145797_a(player.getCommandSenderName());
            }
        }
        player.inventoryContainer.detectAndSendChanges();
    }

    public static void shrinkHeld(EntityPlayer player) {
        net.minecraft.item.ItemStack held = player.getHeldItem();
        if (held != null && --held.stackSize <= 0) player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
    }

    public static boolean loaded(World world, BlockPos pos) {
        return world.blockExists(pos.getX(), pos.getY(), pos.getZ());
    }

    public static TileEntity tile(World world, BlockPos pos) {
        return world.getTileEntity(pos.getX(), pos.getY(), pos.getZ());
    }

    private static Block block(World world, BlockPos pos) {
        return world.getBlock(pos.getX(), pos.getY(), pos.getZ());
    }

    public static boolean peaceful(World world) {
        return world.difficultySetting == EnumDifficulty.PEACEFUL;
    }

    public static boolean isFlat(World world) {
        return world.getWorldInfo().getTerrainType() == WorldType.FLAT;
    }

    public static boolean solid(World world, BlockPos pos) {
        return block(world, pos).getCollisionBoundingBoxFromPool(world, pos.getX(), pos.getY(), pos.getZ()) != null;
    }

    public static boolean fits(World world, EntityLiving mob, BlockPos pos, Vec3 spot) {
        AxisAlignedBB box = AxisAlignedBB.getBoundingBox(spot.x - mob.width / 2, spot.y, spot.z - mob.width / 2, spot.x + mob.width / 2, spot.y + mob.height, spot.z + mob.width / 2);
        return (mob.isImmuneToFire() || block(world, pos).getMaterial() != Material.lava) && world.func_147461_a(box).isEmpty();
    }

    private static net.minecraft.util.Vec3 vec(Vec3 v) {
        return net.minecraft.util.Vec3.createVectorHelper(v.x, v.y, v.z);
    }

    public static boolean clear(World world, Vec3 from, Vec3 to) {
        return world.func_147447_a(vec(from), vec(to), false, true, false) == null;
    }

    public static EntityItem itemEntity(World world, double x, double y, double z, ItemStack stack) {
        EntityItem item = new EntityItem(world, x, y, z, stack.raw());
        item.delayBeforeCanPickup = 10;
        return item;
    }

    public static void protect(EntityItem entity) {
        sparkle(entity);
        if (entity.isEntityInvulnerable() || entity.worldObj.isRemote) return;
        NBTTagCompound tag = new NBTTagCompound();
        entity.writeToNBT(tag);
        tag.setBoolean("Invulnerable", true);
        entity.readFromNBT(tag);
    }

    public static boolean spawn(World world, Entity entity) {
        return world.spawnEntityInWorld(entity);
    }

    public static void particles(World world, String name, double x, double y, double z, int count, double dx, double dy, double dz, double speed) {
        String type = switch (name) {
            case "totem" -> "fireworksSpark";
            case "portal" -> "portal";
            default -> "explode";
        };
        if (world instanceof WorldServer server) server.func_147487_a(type, x, y, z, count, dx, dy, dz, speed);
    }

    static String soundName(SoundEvent sound) {
        String name = SOUNDS.get(sound.name());
        if (name == null) TroveOfWonders.LOGGER.warn("Unknown sound {}", sound.name());
        return name == null ? "random.click" : name;
    }

    public static void sound(World world, double x, double y, double z, SoundEvent sound, SoundSource source, float volume, float pitch) {
        world.playSoundEffect(x, y, z, soundName(sound), volume, pitch);
    }

    public static void place(World world, BlockPos pos, BlockState state) {
        Placed placed = Placed.of(state);
        String name = "minecraft:" + placed.name();
        if (!Block.blockRegistry.containsKey(name) && MISSING.add(name)) TroveOfWonders.LOGGER.error("Unknown block {} for {}", name, state.getBlock().name);
        world.setBlock(pos.getX(), pos.getY(), pos.getZ(), (Block) Block.blockRegistry.getObject(name), placed.meta(), 2);
        if (world.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ()) != placed.meta()) world.setBlockMetadataWithNotify(pos.getX(), pos.getY(), pos.getZ(), placed.meta(), 2);
    }

    public static void placeChest(World world, BlockPos pos, ChestType type, Direction facing, int radius) {
        world.setBlock(pos.getX(), pos.getY(), pos.getZ(), ModRegistry.CHESTS.get(type).get(), facing.flatIndex() | TroveChestBlock.SEALED, 2);
        if (tile(world, pos) instanceof TroveChestBlockEntity chest) chest.guardians().arm(radius);
    }

    public static boolean replaceable(World world, BlockPos pos) {
        Block block = block(world, pos);
        return block.isReplaceable(world, pos.getX(), pos.getY(), pos.getZ()) || block.getMaterial().isReplaceable() || block.getMaterial().isLiquid() || plant(block);
    }

    private static boolean plant(Block block) {
        return block instanceof BlockLog || block instanceof BlockLeaves || block instanceof BlockVine || block instanceof BlockBush || block instanceof BlockHugeMushroom;
    }

    public static void clearPlants(World world, int x, int y, int z) {
        for (int top = Math.max(y, world.getHeightValue(x, z)) + 1; top >= y - 1; top--) if (plant(world.getBlock(x, top, z))) world.setBlockToAir(x, top, z);
    }

    public static void fillVanilla(IInventory chest, String name, Random random) {
        ChestGenHooks info = ChestGenHooks.getInfo(CHESTS.getOrDefault(name, ChestGenHooks.DUNGEON_CHEST));
        WeightedRandomChestContent.generateChestContents(random, info.getItems(random), chest, info.getCount(random));
    }

    private V() {}
}
