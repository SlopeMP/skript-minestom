package ch.njol.skript.events;

import ch.njol.skript.Skript;
import ch.njol.skript.events.luckperms.*;
import ch.njol.skript.events.wrapper.*;
import ch.njol.skript.lang.util.SimpleEvent;

public class SimpleEvents {

	static {
		Skript.registerEvent("Player Connect", SimpleEvent.class, CustomConnectWrapper.class, "[player] connect[ing]")
			.description("Called when a player is connecting to the server.")
			.examples("on player connect:");
		Skript.registerEvent("Player Leave", SimpleEvent.class, PlayerDisconnectWrapper.class, "[player] (quit[ting]|disconnect[ing]|log[ ]out|logging out|leav(e|ing))")
			.description("Called when a player leaves the server.")
			.examples("on player quit:");
		Skript.registerEvent("Player Chat", SimpleEvent.class, PlayerChatWrapper.class, "[player] chat")
			.description("Called when a player chats.")
			.examples("on chat:");
		Skript.registerEvent("Swap Hand Item", SimpleEvent.class, PlayerSwapItemWrapper.class, "swap[ping of] [(hand|held)] item[s]")
			.description("Called when a player swaps items in their hands.")
			.examples("on swap hand item:");
		Skript.registerEvent("Inventory Click", SimpleEvent.class, InventoryPreClickWrapper.class, "inventory click")
			.description("Called when a player clicks while in an inventory.")
			.examples("on inventory click:");
		Skript.registerEvent("Inventory Open", SimpleEvent.class, InventoryOpenWrapper.class, "inventory open")
			.description("Called when a player opens an inventory.")
			.examples("on inventory open:");
		Skript.registerEvent("Inventory Close", SimpleEvent.class, InventoryCloseWrapper.class, "inventory close")
			.description("Called when a player closes an inventory.")
			.examples("on inventory close:");
		Skript.registerEvent("Server List Ping", SimpleEvent.class, ServerListPingWrapper.class, "server[ ]list ping")
			.description("Called when the client pings this server from their server list.")
			.examples("on server list ping:");
		Skript.registerEvent("Player Load", SimpleEvent.class, PlayerLoadedWrapper.class, "player load[ed]")
			.description("Called when the client says it has finished loading into the world.")
			.examples("on player load");
		Skript.registerEvent("Combust", SimpleEvent.class, EntitySetFireWrapper.class, "combust[ing]", "[entity] catch[ing] [on] fire")
			.description("Called when an entity catches on fire.")
			.examples("on combust:\n\tcancel event");
		Skript.registerEvent("Extinguish", SimpleEvent.class, EntityFireExtinguishWrapper.class, "[entity] extinguish[ing]")
			.description("Called when an entity is extinguished from fire.")
			.examples("on extinguish:");
		Skript.registerEvent("Item Merge", SimpleEvent.class, EntityItemMergeWrapper.class, "item merg(e|ing)")
			.description("Called when two dropped item entities merge into one.")
			.examples("on item merge:\n\tcancel event");
		Skript.registerEvent("Potion Effect Add", SimpleEvent.class, EntityPotionAddWrapper.class,
				"potion [effect] add[ed]", "[entity] gain[ing] [a] potion [effect]")
			.description("Called when an entity receives a potion effect.")
			.examples("on potion effect add:");
		Skript.registerEvent("Potion Effect Remove", SimpleEvent.class, EntityPotionRemoveWrapper.class,
				"potion [effect] remov(e|ed|al)", "[entity] los(e|ing) [a] potion [effect]")
			.description("Called when a potion effect is removed from an entity.")
			.examples("on potion effect remove:");
		Skript.registerEvent("Chunk Load", SimpleEvent.class, InstanceChunkLoadWrapper.class, "chunk load[ing]")
			.description("Called when a chunk is loaded in an instance.")
			.examples("on chunk load:");
		Skript.registerEvent("Chunk Unload", SimpleEvent.class, InstanceChunkUnloadWrapper.class, "chunk unload[ing]")
			.description("Called when a chunk is unloaded from an instance.")
			.examples("on chunk unload:");
		Skript.registerEvent("Sign Change", SimpleEvent.class, PlayerEditSignWrapper.class, "sign (chang(e|ing)|edit[ing])")
			.description("Called when a player finishes editing a sign.")
			.examples("on sign change:");
		Skript.registerEvent("Book Edit", SimpleEvent.class, EditBookWrapper.class, "book edit[ing]")
			.description("Called when a player edits or signs a book.")
			.examples("on book edit:");
		Skript.registerEvent("Resource Pack Status", SimpleEvent.class, PlayerResourcePackStatusWrapper.class, "resource pack (response|status)")
			.description("Called when a player sends a resource pack status response.")
			.examples("on resource pack response:");
		Skript.registerEvent("Bed Leave", SimpleEvent.class, PlayerLeaveBedWrapper.class, "(bed leave|leav(e|ing) [a] bed)")
			.description("Called when a player leaves a bed.")
			.examples("on bed leave:");
		Skript.registerEvent("Inventory Item Change", SimpleEvent.class, InventoryItemChangeWrapper.class, "inventory item chang(e|ing)")
			.description("Called when an item inside an inventory slot changes.")
			.examples("on inventory item change:");
		Skript.registerEvent("Creative Inventory Action", SimpleEvent.class, CreativeInventoryActionWrapper.class, "creative inventory [action]")
			.description("Called when a player modifies their inventory in creative mode.")
			.examples("on creative inventory action:");
		Skript.registerEvent("Experience Pickup", SimpleEvent.class, PickupExperienceWrapper.class, "(xp|experience) (pick[ ]up|picking up)")
			.description("Called when a player picks up an experience orb.")
			.examples("on xp pickup:");
		Skript.registerEvent("Block Update / Physics", SimpleEvent.class, InstanceBlockUpdateWrapper.class, "block (update|physics)")
			.description("Called when a block updates in an instance.")
			.examples("on block physics:");
		Skript.registerEvent("Cancel Digging", SimpleEvent.class, PlayerCancelDiggingWrapper.class, "[player] cancel digging")
			.description("Called when a player cancels digging a block.")
			.examples("on cancel digging:");
		Skript.registerEvent("Anvil Input / Rename", SimpleEvent.class, PlayerAnvilInputWrapper.class, "anvil (input|renam(e|ing))")
			.description("Called when a player types a name into an anvil.")
			.examples("on anvil rename:");
		Skript.registerEvent("Client Settings Change", SimpleEvent.class, PlayerSettingsChangeWrapper.class, "[player] [client] settings chang(e|ing)")
			.description("Called when a player updates their client settings (locale, view distance, etc.).")
			.examples("on client settings change:");
		Skript.registerEvent("Plugin Message", SimpleEvent.class, PlayerPluginMessageWrapper.class, "[player] plugin message")
			.description("Called when a player sends a custom plugin channel message.")
			.examples("on plugin message:");
		Skript.registerEvent("Player Transfer", SimpleEvent.class, OutgoingTransferWrapper.class, "[player] [outgoing] transfer")
			.description("Called when a player is being transferred to another server.")
			.examples("on player transfer:");
		Skript.registerEvent("World / Instance Load", SimpleEvent.class, InstanceRegisterWrapper.class, "(world|instance) load[ing]")
			.description("Called when a world/instance is registered on the server.")
			.examples("on world load:");
		Skript.registerEvent("World / Instance Unload", SimpleEvent.class, InstanceUnregisterWrapper.class, "(world|instance) unload[ing]")
			.description("Called when a world/instance is unregistered from the server.")
			.examples("on world unload:");
		Skript.registerEvent("Entity Add To World", SimpleEvent.class, AddEntityToInstanceWrapper.class, "entity add[ed] to (world|instance)")
			.description("Called when an entity is added to a world/instance.")
			.examples("on entity add to world:");
		Skript.registerEvent("Entity Remove From World", SimpleEvent.class, RemoveEntityFromInstanceWrapper.class, "entity remov(e|ed) from (world|instance)")
			.description("Called when an entity is removed from a world/instance.")
			.examples("on entity remove from world:");
		Skript.registerEvent("Server Stop", SimpleEvent.class, ServerStopEvent.class, "server (stop[ping]|shut[ ]down)")
			.description("Called when the server is shutting down.")
			.examples("on server stop:");
		Skript.registerEvent("Tool/Held Slot Change", SimpleEvent.class, PlayerChangeHeldSlotWrapper.class, "[player['s]] (tool|item held|held item) chang(e|ing)")
			.description("Called when a player changes their held item slot.")
			.examples("""
				on held item change:
					broadcast "%event-slot%" # broadcasts the currently held slot
					broadcast "%future event-slot%" # broadcasts the held slot they're changing to""");
		Skript.registerEvent("Player GameMode Change", SimpleEvent.class, PlayerGameModeChangeWrapper.class, "game[ ]mode change")
			.description("Called when a player's gamemode is about to be changed.")
			.examples("on gamemode change:");
		Skript.registerEvent("Player GameMode Request", SimpleEvent.class, PlayerGameModeRequestWrapper.class, "game[ ]mode [change] request")
			.description("Called when a player requests to change their gamemode (F3 + F4 Menu).")
			.examples("""
				on gamemode request:
					player's permission level >= 2
					set player's gamemode to event-gamemode""");
		Skript.registerEvent("Stab Attack", SimpleEvent.class, PlayerStabWrapper.class, "[player] stab[bing] [attack]")
			.description("Called when a player attempts to use a piercing item.")
			.examples("on stab attack:");
		Skript.registerEvent("Spectate", SimpleEvent.class, PlayerSpectateWrapper.class, "[player] [start] spectat(e|ing)")
			.description("Called when a player attempts to start spectating an entity.")
			.examples("""
				on spectate:
					broadcast "%event-target%\"""");
		Skript.registerEvent("Player Respawn", SimpleEvent.class, PlayerRespawnWrapper.class, "[player] respawn")
			.description("Called when a player is about to respawn.")
			.examples("""
				on respawn:
					set event-respawn-point to position(0, 42, 0)""");
		Skript.registerEvent("Player Pick Entity", SimpleEvent.class, PlayerPickEntityWrapper.class, "[player] pick entity")
			.description("Called when a player middle clicks on an entity.")
			.examples("""
				on player pick entity:
					broadcast "%event-target%"
					broadcast "%event-includes-data%" # whether data should be included from the picked entity (ctrl + middle click)""");
		Skript.registerEvent("Player Pick Block", SimpleEvent.class, PlayerPickBlockWrapper.class, "[player] pick block")
			.description("Called when a player middle clicks on a block.")
			.examples("""
				on player pick block:
					broadcast "%event-includes-data%" # whether data should be included from the picked block (ctrl + middle click)""");
		Skript.registerEvent("Entity Velocity", SimpleEvent.class, EntityVelocityWrapper.class, "entity velocity [change]")
			.description("""
				Called when an entity's velocity is about to change.
				Cancelling this keeps the entity's current velocity.""")
			.examples("""
				on entity velocity:
					if event-entity is a player:
						set event-vector to event-vector * 2 # double every push a player receives""");
		Skript.registerEvent("Player Move", SimpleEvent.class, PlayerMoveWrapper.class, "[player] move")
			.description("Called when a player attempts to move")
			.examples("on player move:");
		Skript.registerEvent("Cancel Item Use", SimpleEvent.class, PlayerCancelItemUseWrapper.class, "[player] cancel item us(e|age)")
			.description("Called when a player cancels their item usage before it finishes.")
			.examples("on player cancel item use:");
		Skript.registerEvent("Begin Item Use", SimpleEvent.class, PlayerBeginItemUseWrapper.class, "[player] begin item us(e|age)")
			.description("Called when a player begins to use (consume) their item.")
			.examples("on player begin item use:");
		Skript.registerEvent("Finish Item Use", SimpleEvent.class, PlayerFinishItemUseWrapper.class, "[player] finish item us(e|age)")
			.description("Called when a player completes their item usage.")
			.examples("on player finish item use:");
		Skript.registerEvent("Bundle Item Select", SimpleEvent.class, InventoryBundleItemSelectWrapper.class, "bundle item select")
			.description("Called when a player scrolls on an item to select a bundle item. Also called when the player stops hovering over the item.")
			.examples("on bundle item select:");
		Skript.registerEvent("Effect Command", SimpleEvent.class, EffectCommandEvent.class, "effect command")
			.description("Called when a player runs an effect command.")
			.examples("on effect command:");
		Skript.registerEvent("Unknown Command", SimpleEvent.class, UnknownCommandEvent.class, "unknown command [execution]")
			.description("Called when a sender executes an unknown/unregistered command.")
			.examples("on unknown command:");

		// LuckPerms
		Skript.registerEvent("Group Add", SimpleEvent.class, GroupAddEvent.class, "group add")
			.description("Called when a player receives a luckperms group.")
			.examples("on group add:");
		Skript.registerEvent("Permission Add", SimpleEvent.class, PermissionAddEvent.class, "permission add")
			.description("Called when a player receives a luckperms permission.")
			.examples("on permission add:");
		Skript.registerEvent("Prefix Add", SimpleEvent.class, PrefixAddEvent.class, "prefix add")
			.description("Called when a player receives a luckperms prefix.")
			.examples("on prefix add:");
		Skript.registerEvent("Suffix Add", SimpleEvent.class, SuffixAddEvent.class, "suffix add")
			.description("Called when a player receives a luckperms suffix.")
			.examples("on suffix add:");
		Skript.registerEvent("Group Remove", SimpleEvent.class, GroupRemoveEvent.class, "group remove")
			.description("Called when a player loses a luckperms group.")
			.examples("on group remove:");
		Skript.registerEvent("Permission Remove", SimpleEvent.class, PermissionRemoveEvent.class, "permission remove")
			.description("Called when a player loses a luckperms permission.")
			.examples("on permission remove:");
		Skript.registerEvent("Prefix Remove", SimpleEvent.class, PrefixRemoveEvent.class, "prefix remove")
			.description("Called when a player loses a luckperms prefix.")
			.examples("on prefix remove:");
		Skript.registerEvent("Suffix Remove", SimpleEvent.class, SuffixRemoveEvent.class, "suffix remove")
			.description("Called when a player loses a luckperms suffix.")
			.examples("on suffix remove:");
	}

}
