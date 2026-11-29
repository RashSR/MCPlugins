package fillblocks;
import net.canarymod.Canary;
import net.canarymod.api.entity.living.humanoid.Player;
import fillblocks.PluginState;
import utils.Utils;
import net.canarymod.chat.ChatFormat;
import net.canarymod.api.factory.ItemFactory;
import net.canarymod.api.inventory.Item;
import net.canarymod.api.inventory.ItemType;
import net.canarymod.api.world.blocks.BlockType;
import net.canarymod.api.world.blocks.Block;
import net.canarymod.api.world.position.Location;
import net.canarymod.api.world.World;

public class FillBlocksInstance {
    
    private Player player;
    private PluginState state;
    private Block firstBlock = null;
    private Block secondBlock = null;

    public FillBlocksInstance(Player player){
        if(player == null)
            throw new IllegalArgumentException(FillBlocks.pluginName + " Player cant be null");

        this.player = player;
        
        startPlugin();
    }

    private void startPlugin(){
        showStartMessage();
        givePlayerStartItems();
        this.state = PluginState.ENABLED;
    }

    private void showStartMessage(){
        String serverMessage = ChatFormat.DARK_GREEN + "FillBlocks ist jetzt " + ChatFormat.GOLD + 
        "aktiviert" + ChatFormat.DARK_GREEN + ". \nGeben sie den" + ChatFormat.GOLD + 
        "Startblock" + ChatFormat.DARK_GREEN + " an.";
        Utils.BroadcastServerMessage(FillBlocks.pluginName, serverMessage);
    }

    private void givePlayerStartItems(){
        ItemFactory factory = Canary.factory().getItemFactory();
        Item airItem = factory.newItem(ItemType.BlazeRod);
        Item restartItem = factory.newItem(ItemType.Stick);
        Item resetItem = factory.newItem(ItemType.Bone);

        airItem.setDisplayName(ChatFormat.BLUE + "Bloecke zu Luft");
        restartItem.setDisplayName(ChatFormat.GREEN + "Neustart");
        resetItem.setDisplayName(ChatFormat.RED + "Reset");

        player.getInventory().setSlot(0, restartItem);
        player.getInventory().setSlot(1, airItem);
        player.getInventory().setSlot(8, resetItem);  
    }

    public void handleItemUseHookEvent(Item heldItem){
        if(heldItem.getType() == ItemType.Stick && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.GREEN + "Neustart") && this.state == PluginState.NOT_ENABLED)
            startPlugin();
        else if(this.state != PluginState.NOT_ENABLED){
            if(heldItem.getType() == ItemType.Bone && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.RED + "Reset"))
                resetPlugin();
            else if(heldItem.getType() == ItemType.BlazeRod && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.BLUE + "Bloecke zu Luft") && this.state == PluginState.SECOND_BLOCK_SELECTED)
                changeBlocks(BlockType.Air, null);
        }
    }

    public void handleBlockSelection(Block clickedBlock){
        if(this.state == PluginState.ENABLED){
            firstBlock = clickedBlock;
            this.state = PluginState.FIRST_BLOCK_SELECTED;

            String serverMessage = ChatFormat.GOLD + "Startblock" + ChatFormat.DARK_GREEN + " hat die Koordinaten " + 
                ChatFormat.GOLD + firstBlock.getX() + ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + firstBlock.getY() + 
                ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + firstBlock.getZ() + ChatFormat.DARK_GREEN + ".";
            Utils.BroadcastServerMessage(FillBlocks.pluginName, serverMessage);

            serverMessage = ChatFormat.DARK_GREEN + "Geben sie den " + ChatFormat.GOLD + "Zielblock" + ChatFormat.DARK_GREEN + " an.";
            Utils.BroadcastServerMessage(FillBlocks.pluginName, serverMessage);
        }
        else if(this.state == PluginState.FIRST_BLOCK_SELECTED){
            secondBlock = clickedBlock;
            this.state = PluginState.SECOND_BLOCK_SELECTED;
            
            String serverMessage = ChatFormat.GOLD + "Zielblock" + ChatFormat.DARK_GREEN + " hat die Koordinaten " +
                ChatFormat.GOLD + secondBlock.getX() + ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + secondBlock.getY() +
                ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + secondBlock.getZ() + ChatFormat.DARK_GREEN + ".";
            Utils.BroadcastServerMessage(FillBlocks.pluginName, serverMessage);
            
            int totalBlocks = Utils.CalculateBlockCountInVolume(firstBlock, secondBlock);
            serverMessage = ChatFormat.DARK_GREEN + "Es wurden " + ChatFormat.GOLD + totalBlocks + ChatFormat.DARK_GREEN + " Bloecke erfasst.";
            Utils.BroadcastServerMessage(FillBlocks.pluginName, serverMessage);

            serverMessage = ChatFormat.DARK_GREEN + "Geben sie den " + ChatFormat.GOLD + "BlockTyp" + ChatFormat.DARK_GREEN + 
                " an. Klicken sie hierfür auf den gewünschten Block oder das BlazeRod Item in der Hotbar.";
            Utils.BroadcastServerMessage(FillBlocks.pluginName, serverMessage);
        }
        //Is needed to determine to which blocktype the selected blocks are changed
        else if(this.state == PluginState.SECOND_BLOCK_SELECTED){
            changeBlocks(clickedBlock.getType(), clickedBlock);
        }
    }

    private void changeBlocks(BlockType blockType, Block clickedBlock){
        int blocksChanged = changeVolumeToBlockType(blockType, clickedBlock);

        //the result of getMachineName is e.g. "minecraft:grass" -> show user only the blockType after minecraft:
        String typeString = ChatFormat.GOLD + blockType.getMachineName().split(":")[1];
        String serverMessage = ChatFormat.DARK_GREEN + "Es wurden " + ChatFormat.GOLD + blocksChanged + 
            ChatFormat.DARK_GREEN + " Bloecke durch " + typeString + ChatFormat.DARK_GREEN + 
            " ersetzt. \nFillBlocks ist jetzt " + ChatFormat.GOLD + "deaktiviert" + ChatFormat.DARK_GREEN + ".";
        Utils.BroadcastServerMessage(FillBlocks.pluginName, serverMessage);
        resetPlugin();
    }

    private int changeVolumeToBlockType(BlockType blockType, Block clickedBlock){
        int xmin = Math.min(firstBlock.getX(), secondBlock.getX());
        int xmax = Math.max(firstBlock.getX(), secondBlock.getX());
        int ymin = Math.min(firstBlock.getY(), secondBlock.getY());
        int ymax = Math.max(firstBlock.getY(), secondBlock.getY());
        int zmin = Math.min(firstBlock.getZ(), secondBlock.getZ());
        int zmax = Math.max(firstBlock.getZ(), secondBlock.getZ());
        World world = firstBlock.getWorld();

        for(int x = xmin; x <= xmax; x++){
            for(int y = ymin; y <= ymax; y++){
                for(int z = zmin; z <= zmax; z++){
                    Location targetLocation = new Location(x, y, z);
                    world.setBlockAt(targetLocation, blockType);
                    
                    //This ensures that the correct blockType is used except for 1.8 blocks
                    if(clickedBlock != null && clickedBlock.getData() != 0){
                        Block placedBlock = world.getBlockAt(x, y, z);
                        placedBlock.setData(clickedBlock.getData());
                        placedBlock.update();
                    }
                }
            }
        }

        int blocksChanged = (xmax - xmin + 1) * (ymax - ymin + 1) * (zmax - zmin + 1);
        return blocksChanged;
    }

    public void resetPlugin(){
        Utils.BroadcastServerMessage(FillBlocks.pluginName, ChatFormat.RED + "Plugin wurde zurueckgesetzt.");
        this.state = PluginState.NOT_ENABLED;
    }

}