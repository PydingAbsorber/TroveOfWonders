package com.pyding.trove.game;

import com.pyding.trove.ChestType;
import com.pyding.trove.ModRegistry;
import com.pyding.trove.TroveConfig;
import com.pyding.trove.loot.ChestLoot;
import com.pyding.trove.loot.LootManager;
import com.pyding.trove.loot.LootRarity;
import com.pyding.trove.loot.Reward;
import com.pyding.trove.network.OpenGamePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class GameSession {
    private static final int DESERT_ITEMS = 6;
    private static final int REELS = 3;
    private static final int GLADIATORS = 8;

    private record Move(int roll, int node, boolean lap) {}

    public static OpenGamePayload create(BlockPos pos, ChestType type, ServerPlayer player) {
        RandomSource random = player.getRandom();
        ChestLoot loot = LootManager.get(type);
        boolean pity = Pity.isDue(player, type) && loot.has(LootRarity.LEGENDARY);
        OpenGamePayload game = switch (type) {
            case WATER -> {
                int min = Math.min(TroveConfig.WATER_MIN.get(), TroveConfig.WATER_MAX.get());
                yield withDecoys(pos, type, loot, random, pity, min + random.nextInt(TroveConfig.WATER_MAX.get() - min + 1));
            }
            case DESERT -> withDecoys(pos, type, loot, random, pity, DESERT_ITEMS);
            case MAGIC -> withDecoys(pos, type, loot, random, pity, 1);
            case WEAPON -> withDecoys(pos, type, loot, random, pity, GLADIATORS);
            case CASINO -> casino(pos, loot, random, pity);
            case TYCOON -> tycoon(pos, loot, random, pity, player);
        };
        Pity.record(player, type, prizes(game).stream().anyMatch(r -> r.rarity() == LootRarity.LEGENDARY));
        return game;
    }

    public static List<Reward> prizes(OpenGamePayload game) {
        return switch (game.chest()) {
            case WATER, DESERT, MAGIC, WEAPON -> List.of(game.items().get(game.value()));
            case TYCOON -> List.of(game.items().getFirst());
            case CASINO -> game.items().stream().map(r -> r.multiplied(game.value())).toList();
        };
    }

    private static Reward prize(ChestLoot loot, RandomSource random, boolean pity) {
        return loot.rollItem(random, pity ? LootRarity.LEGENDARY : loot.rollRarity(random));
    }

    private static OpenGamePayload withDecoys(BlockPos pos, ChestType type, ChestLoot loot, RandomSource random, boolean pity, int count) {
        List<Reward> items = new ArrayList<>(count);
        for (int i = 1; i < count; i++) items.add(loot.roll(random));
        int winner = random.nextInt(count);
        items.add(winner, prize(loot, random, pity));
        return new OpenGamePayload(pos, type, random.nextLong(), items, winner, Optional.empty(), Optional.empty(), 0);
    }

    private static OpenGamePayload casino(BlockPos pos, ChestLoot loot, RandomSource random, boolean pity) {
        int guaranteed = pity ? random.nextInt(REELS) : 0;
        List<Reward> reels = new ArrayList<>(REELS);
        for (int i = 0; i < REELS; i++) reels.add(prize(loot, random, pity && i == guaranteed));
        if (random.nextFloat() < TroveConfig.JACKPOT_CHANCE.get()) {
            Reward shared = reels.get(guaranteed);
            reels.replaceAll(r -> shared);
        }
        ItemStack first = reels.getFirst().stack();
        boolean jackpot = reels.stream().allMatch(r -> ItemStack.isSameItemSameComponents(r.stack(), first));
        return new OpenGamePayload(pos, ChestType.CASINO, random.nextLong(), reels, jackpot ? TroveConfig.JACKPOT_MULTIPLIER.get() : 1,
                Optional.empty(), Optional.empty(), 0);
    }

    private static OpenGamePayload tycoon(BlockPos pos, ChestLoot loot, RandomSource random, boolean pity, ServerPlayer player) {
        BoardData board = player.getData(ModRegistry.BOARD);
        if (!board.isReady()) board = BoardData.create(loot, random);
        BoardData renewed = BoardData.create(loot, random);

        List<Move> moves = new ArrayList<>(BoardData.DIE);
        int node = board.position();
        boolean lap = false;
        boolean branch = false;
        for (int roll = 1; roll <= BoardData.DIE; roll++) {
            node = BoardData.next(node, roll == 1);
            lap |= node == 0;
            branch |= BoardData.isBranch(node);
            moves.add(new Move(roll, node, lap));
        }

        LootRarity target = pity ? LootRarity.LEGENDARY : branch ? null : loot.rollRarity(random);
        Move move = chooseMove(moves, target, board, renewed, loot, random);
        BoardData landing = move.lap ? renewed : board;
        if (pity && landing.cell(move.node).rarity() != LootRarity.LEGENDARY) landing.setCell(move.node, loot.rollItem(random, LootRarity.LEGENDARY));

        player.setData(ModRegistry.BOARD, landing.at(move.node));
        return new OpenGamePayload(pos, ChestType.TYCOON, random.nextLong(), List.of(landing.cell(move.node)), 0,
                Optional.of(board.at(board.position())), move.lap ? Optional.of(landing.at(move.node)) : Optional.empty(), move.roll);
    }

    private static Move chooseMove(List<Move> moves, LootRarity target, BoardData board, BoardData renewed, ChestLoot loot, RandomSource random) {
        if (target == null) return pick(moves, random);
        List<Move> matching = moves.stream().filter(m -> (m.lap ? renewed : board).cell(m.node).rarity() == target).toList();
        if (!matching.isEmpty()) return pick(matching, random);
        List<Move> unseen = moves.stream().filter(Move::lap).toList();
        if (unseen.isEmpty()) return pick(moves, random);
        Move move = pick(unseen, random);
        renewed.setCell(move.node, loot.rollItem(random, target));
        return move;
    }

    private static Move pick(List<Move> moves, RandomSource random) {
        return moves.get(random.nextInt(moves.size()));
    }

    private GameSession() {}
}
