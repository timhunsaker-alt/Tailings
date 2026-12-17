package dev.wildcatter.tailings.fabric.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import dev.wildcatter.block.BigPartBlock;
import dev.wildcatter.multiblock.BigParts;
import dev.wildcatter.tailings.TailingsBlocks;
import dev.wildcatter.tailings.TailingsItems;
import dev.wildcatter.tailings.block.DrillBlockEntity;
import dev.wildcatter.tailings.block.PlantBlockEntity;
import dev.wildcatter.tailings.block.SorterMenu;
import dev.wildcatter.tailings.client.DrillScreen;
import dev.wildcatter.tailings.client.PitPanelScreen;
import dev.wildcatter.tailings.client.SorterScreen;
import dev.wildcatter.tailings.item.BlastLoggerItem;
import dev.wildcatter.tailings.platform.Platform;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestServerContext;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.sdl.SDLKeyboard;
import org.lwjgl.sdl.SDLKeycode;

/**
 * Tailings' own three screens, worked from the keyboard alone: the ore sorter's, a pit panel (the blast logger's) and the tunnel boring
 * machine's cab. None of them reads a key itself, so what is checked is that Minecraft's own keys reach them: Tab and Shift+Tab to a
 * button, Enter, Space and the keypad's Enter to press it, the inventory key and Escape to close. Each press goes to the game's own
 * keyboard handler as the window's event would, and what a button did is read from the server.
 */
final class KeyClientScenes {
	private final ClientGameTestContext context;
	private final TestServerContext server;
	private final int up;

	KeyClientScenes(ClientGameTestContext context, TestServerContext server, int up) {
		this.context = context;
		this.server = server;
		this.up = up;
	}

	void run() {
		BlockPos sorter = new BlockPos(404, up, -404);
		BlockPos cab = new BlockPos(394, up, -410);
		server.runCommand("tp @p 400.5 " + up + " -399.5 180 0");
		server.runCommand("gamemode creative @p");
		context.waitTicks(40);
		server.runOnServer(srv -> {
			ServerLevel level = srv.overworld();
			for (BlockPos at : BlockPos.betweenClosed(384, up - 1, -424, 414, up - 1, -394)) {
				level.setBlock(at, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS);
			}
			part(level, TailingsBlocks.ORE_SORTER, sorter);
			part(level, TailingsBlocks.MAIN_BEAM, cab);
			ServerPlayer player = player(srv);
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(TailingsItems.BLAST_LOGGER));
		});
		context.waitTicks(20);
		oreSorter(sorter);
		blastLogger();
		cab(cab);
		server.runCommand("item replace entity @p weapon.mainhand with air");
		server.runCommand("gamemode spectator @p");
		context.waitTicks(5);
		System.out.println("[tailings-test] keys ok");
	}

	/** The sorter's four W buttons, north first: the one pressed makes its side the waste side. */
	private void oreSorter(BlockPos at) {
		Consumer<ServerPlayer> open = player -> player.openMenu(new SimpleMenuProvider((id, inventory, opener) -> new SorterMenu(id, inventory,
				(PlantBlockEntity) player.level().getBlockEntity(at)), Component.literal("Ore Sorter")));
		ToIntFunction<net.minecraft.server.MinecraftServer> waste = srv -> ((PlantBlockEntity) srv.overworld().getBlockEntity(at)).sorter().waste();
		open("the ore sorter's screen", SorterScreen.class, open);
		expect("no waste side to start with", waste, -1);
		press(InputConstants.KEY_TAB);
		press(InputConstants.KEY_RETURN);
		expect("Tab and Enter should make north the waste side", waste, 0);
		press(InputConstants.KEY_TAB);
		press(InputConstants.KEY_SPACE);
		expect("Tab and Space should make east the waste side", waste, 1);
		press(InputConstants.KEY_TAB, SDLKeycode.SDL_KMOD_LSHIFT);
		press(InputConstants.KEY_NUMPADENTER);
		expect("Shift+Tab and the keypad's Enter should make north the waste side again", waste, 0);
		closes("the ore sorter's screen", SorterScreen.class, open);
	}

	/** The blast logger's panel: minus and plus for the row delay, then for the hole delay. */
	private void blastLogger() {
		// sneak and use with the logger in hand open its panel
		Consumer<ServerPlayer> open = player -> {
			player.setShiftKeyDown(true);
			player.getMainHandItem().use(player.level(), player, InteractionHand.MAIN_HAND);
			player.setShiftKeyDown(false);
		};
		ToIntFunction<net.minecraft.server.MinecraftServer> row = srv -> BlastLoggerItem.rowMs(player(srv).getMainHandItem());
		ToIntFunction<net.minecraft.server.MinecraftServer> hole = srv -> BlastLoggerItem.holeMs(player(srv).getMainHandItem());
		int row0 = server.computeOnServer(row::applyAsInt), hole0 = server.computeOnServer(hole::applyAsInt);
		open("the blast logger's panel", PitPanelScreen.class, open);
		press(InputConstants.KEY_TAB);
		press(InputConstants.KEY_TAB);
		press(InputConstants.KEY_RETURN);
		expect("Tab twice and Enter should add to the row delay", row, row0 + 1);
		press(InputConstants.KEY_TAB);
		press(InputConstants.KEY_SPACE);
		expect("Tab and Space should take from the hole delay", hole, hole0 - 1);
		expect("and leave the row delay", row, row0 + 1);
		closes("the blast logger's panel", PitPanelScreen.class, open);
	}

	/** The cab's course buttons, Y-, Y+, L- and L+, 8 m of flat at a press. */
	private void cab(BlockPos at) {
		Consumer<ServerPlayer> open = player -> Platform.INSTANCE.openDrill(player, (DrillBlockEntity) player.level().getBlockEntity(at));
		ToIntFunction<net.minecraft.server.MinecraftServer> flat = srv -> ((DrillBlockEntity) srv.overworld().getBlockEntity(at)).program().flatLength();
		server.runOnServer(srv -> ((DrillBlockEntity) srv.overworld().getBlockEntity(at)).program().setFlatLength(40));
		server.runCommand("tp @p 396.5 " + up + " -406.5 180 0");
		context.waitTicks(10);
		open("the cab's screen", DrillScreen.class, open);
		for (int i = 0; i < 4; i++) {
			press(InputConstants.KEY_TAB);
		}
		press(InputConstants.KEY_RETURN);
		expect("Tab four times and Enter should add 8 m of flat", flat, 48);
		press(InputConstants.KEY_TAB, SDLKeycode.SDL_KMOD_RSHIFT);
		press(InputConstants.KEY_SPACE);
		press(InputConstants.KEY_SPACE);
		expect("Shift+Tab and Space twice should take 16 m", flat, 32);
		closes("the cab's screen", DrillScreen.class, open);
	}

	// ---- helpers ----------------------------------------------------------------------------------------------------------------------

	private static ServerPlayer player(net.minecraft.server.MinecraftServer srv) {
		return srv.getPlayerList().getPlayers().get(0);
	}

	private static void part(ServerLevel level, Block block, BlockPos at) {
		BlockState state = block.defaultBlockState().setValue(BigPartBlock.FACING, Direction.NORTH);
		level.setBlock(at, state, Block.UPDATE_ALL);
		BigParts.grow(level, at, level.getBlockState(at));
	}

	private void open(String what, Class<? extends Screen> screen, Consumer<ServerPlayer> open) {
		server.runOnServer(srv -> open.accept(player(srv)));
		context.waitTicks(10);
		check(context.computeOnClient(client -> screen.isInstance(client.gui.screen())), what + " should open");
	}

	/** The inventory key closes the open screen; opened again, Escape closes it. The server hears of both. */
	private void closes(String what, Class<? extends Screen> screen, Consumer<ServerPlayer> open) {
		press(InputConstants.KEY_E);
		closed("the inventory key should close " + what);
		open(what, screen, open);
		press(InputConstants.KEY_ESCAPE);
		closed("Escape should close " + what);
		System.out.println("[tailings-test] keys: " + what + " ok");
	}

	private void closed(String message) {
		context.waitTicks(5);
		check(context.computeOnClient(client -> client.gui.screen() == null), message);
		check(server.computeOnServer(srv -> player(srv).containerMenu == player(srv).inventoryMenu), message + ", and the server be told");
	}

	private void expect(String what, ToIntFunction<net.minecraft.server.MinecraftServer> read, int want) {
		context.waitTicks(5);
		int have = server.computeOnServer(read::applyAsInt);
		check(have == want, what + ": want " + want + ", have " + have);
	}

	/**
	 * One press and release of the key at {@code key}, with {@code modifiers} held (SDL's bits): the test API's own pressKey sends no
	 * modifiers.
	 */
	private void press(int key, int modifiers) {
		context.runOnClient(client -> {
			KeyEvent event = new KeyEvent(key, SDLKeyboard.SDL_GetKeyFromScancode(key, (short) 0, true), modifiers);
			client.keyboardHandler.keyPress(client.getWindow().handle(), InputConstants.PRESS, event);
			client.keyboardHandler.keyPress(client.getWindow().handle(), InputConstants.RELEASE, event);
		});
		context.waitTick();
	}

	private void press(int key) {
		press(key, 0);
	}

	private static void check(boolean ok, String message) {
		if (!ok) {
			throw new AssertionError("[tailings-test] keys: " + message);
		}
	}
}
