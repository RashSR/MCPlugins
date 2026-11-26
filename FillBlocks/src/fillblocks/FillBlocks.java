package fillblocks;
import net.canarymod.Canary;
import net.canarymod.commandsys.*;
import net.canarymod.chat.MessageReceiver;
import net.canarymod.api.entity.living.humanoid.Player;
import java.util.HashMap;
import com.pragprog.ahmine.ez.EZPlugin;
import net.canarymod.hook.player.BlockRightClickHook;
import net.canarymod.hook.player.BlockLeftClickHook;
import net.canarymod.plugin.PluginListener;
import net.canarymod.hook.HookHandler;
import net.canarymod.api.world.position.Location;
import net.canarymod.api.world.blocks.BlockType;
import net.canarymod.api.world.blocks.Block;
import net.canarymod.hook.player.ItemUseHook;
import net.canarymod.api.inventory.ItemType;
import net.canarymod.chat.ChatFormat;
import net.canarymod.api.factory.ItemFactory;
import net.canarymod.api.inventory.Item;
import net.canarymod.api.world.position.Position;
import net.canarymod.api.world.World;
import utils.Utils;

public class FillBlocks extends EZPlugin implements PluginListener{

  HashMap<Player, FillBlocksInstance> activePluginInstances = new HashMap<>();
  public static final String pluginName = "[FillBlocks]";

  @Override
  public boolean enable() {  
    Canary.hooks().registerListener(this, this);
    return super.enable(); 
  }
  
  @Command(aliases = { "fillblocks" },
            description = "fillblocks plugin",
            permissions = { "*" },
            toolTip = "/fillblocks")
  public void FillBlocksCommand(MessageReceiver caller, String[] args) {
    if (caller instanceof Player player) { 
      if(args.length == 1)
        if (!activePluginInstances.containsKey(player))
          activePluginInstances.put(player, new FillBlocksInstance(player));
                        
      else if(args.length == 2 && args[1].equalsIgnoreCase("reset"))
        resetPlugin(player);
    }
  }

  @HookHandler
  public void BlockLeftClickHookEvent(BlockLeftClickHook event){
    FillBlocksInstance instance = activePluginInstances.get(event.getPlayer());

    if(instance != null){
      Block clickedBlock = event.getBlock();
      handleBlockSelection(clickedBlock);
    }
  }

  @HookHandler
  public void BlockRightClickHookEvent(BlockRightClickHook event){
    FillBlocksInstance instance = activePluginInstances.get(event.getPlayer());

    if(instance != null){ 
      Block clickedBlock = event.getBlockClicked();
      instance.handleBlockSelection(clickedBlock);
    }
  }

  @HookHandler
  public void ItemUseHookEvent(ItemUseHook event){
    Player player = event.getPlayer();
    FillBlocksInstance instance = instances.get(event.getPlayer());

    if(instance != null){
      Item heldItem = player.getItemHeld();
      if(heldItem != null)
        instance.handleItemUseHookEvent(heldItem);
    }
  }

  public void resetPlugin(Player player){
    //TODO tell for which player it is reseted + check if player is in hashmap here or above
    Utils.BroadcastServerMessage(pluginName, ChatFormat.RED + "Plugin wurde zurueckgesetzt.");
    activePluginInstances.remove(player);
  }
  
}