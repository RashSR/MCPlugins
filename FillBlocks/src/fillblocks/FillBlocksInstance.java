package fillblocks;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import net.canarymod.Canary;
import net.canarymod.api.entity.living.humanoid.Player;
import utils.Utils;
import net.canarymod.chat.ChatFormat;
import net.minecraft.nbt.CompressedStreamTools;
import net.canarymod.api.factory.ItemFactory;
import net.canarymod.api.inventory.Item;
import net.canarymod.api.inventory.ItemType;
import net.canarymod.api.nbt.CanaryCompoundTag;
import net.canarymod.api.nbt.CompoundTag;
import net.canarymod.api.world.blocks.BlockType;
import net.canarymod.api.world.blocks.TileEntity;
import net.canarymod.api.world.blocks.properties.BlockProperty;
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
        String playerMessage = ChatFormat.DARK_GREEN + "FillBlocks ist jetzt " + ChatFormat.GOLD + 
        "aktiviert" + ChatFormat.DARK_GREEN + ". \nGeben sie den" + ChatFormat.GOLD + 
        "Startblock" + ChatFormat.DARK_GREEN + " an.";
        Utils.ShowPlayerMessage(player, FillBlocks.pluginName, playerMessage);
    }

    private void givePlayerStartItems(){
        ItemFactory factory = Canary.factory().getItemFactory();
        Item airItem = factory.newItem(ItemType.BlazeRod);
        Item restartItem = factory.newItem(ItemType.Stick);
        Item storeItem = factory.newItem(ItemType.GoldHoe);
        Item retrieveItem = factory.newItem(ItemType.DiamondHoe);
        Item resetItem = factory.newItem(ItemType.Bone);
        

        airItem.setDisplayName(ChatFormat.BLUE + "Bloecke zu Luft");
        restartItem.setDisplayName(ChatFormat.GREEN + "Neustart");
        storeItem.setDisplayName(ChatFormat.GOLD + "Store Item");
        retrieveItem.setDisplayName(ChatFormat.DARK_PURPLE + "Retrieve Item");
        resetItem.setDisplayName(ChatFormat.RED + "Reset");
        

        player.getInventory().setSlot(0, restartItem);
        player.getInventory().setSlot(1, airItem);
        player.getInventory().setSlot(4, storeItem);
        player.getInventory().setSlot(5, retrieveItem);
        player.getInventory().setSlot(8, resetItem);  
    }

    ArrayList<StoredBlock> extracted;
    public void handleItemUseHookEvent(Item heldItem){
        if(heldItem.getType() == ItemType.Stick && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.GREEN + "Neustart") && this.state == PluginState.NOT_ENABLED)
            startPlugin();
        else if(this.state != PluginState.NOT_ENABLED){
            if(heldItem.getType() == ItemType.Bone && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.RED + "Reset"))
                resetPlugin();
            else if(heldItem.getType() == ItemType.BlazeRod && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.BLUE + "Bloecke zu Luft") && this.state == PluginState.SECOND_BLOCK_SELECTED)
                changeBlocks(BlockType.Air, null);
            else if(heldItem.getType() == ItemType.GoldHoe && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.GOLD + "Store Item") && this.state == PluginState.SECOND_BLOCK_SELECTED){
                extracted = extractSelectedBlocks();

                Canary.log.info("Extracted blocks: " + extracted.size());
                this.state = PluginState.BLOCKS_COPIED;
            }
            else if(heldItem.getType() == ItemType.DiamondHoe && heldItem.getDisplayName().equalsIgnoreCase(ChatFormat.DARK_PURPLE + "Retrieve Item") && this.state == PluginState.BLOCKS_COPIED){
                pasteBlocks(player, extracted);
            }
        }
    }
    

    private ArrayList<Block> getAllSelectedBlocks(){
        int xmin = Math.min(firstBlock.getX(), secondBlock.getX());
        int xmax = Math.max(firstBlock.getX(), secondBlock.getX());
        int ymin = Math.min(firstBlock.getY(), secondBlock.getY());
        int ymax = Math.max(firstBlock.getY(), secondBlock.getY());
        int zmin = Math.min(firstBlock.getZ(), secondBlock.getZ());
        int zmax = Math.max(firstBlock.getZ(), secondBlock.getZ());
        World world = firstBlock.getWorld();

        ArrayList<Block> blocks = new ArrayList<>();
        for(int x = xmin; x <= xmax; x++){
            for(int y = ymin; y <= ymax; y++){
                for(int z = zmin; z <= zmax; z++){
                    Block block = world.getBlockAt(x, y, z);
                    blocks.add(block);
                }
            }
        }
        return blocks;
    }


    private ArrayList<StoredBlock> extractSelectedBlocks() {

        int xmin = Math.min(firstBlock.getX(), secondBlock.getX());
        int ymin = Math.min(firstBlock.getY(), secondBlock.getY());
        int zmin = Math.min(firstBlock.getZ(), secondBlock.getZ());

        ArrayList<StoredBlock> storedBlocks = new ArrayList<>();

        for (Block block : getAllSelectedBlocks()) {

            int relativeX = block.getX() - xmin;
            int relativeY = block.getY() - ymin;
            int relativeZ = block.getZ() - zmin;

            short typeId = block.getTypeId();
            short data = block.getData();

            StringBuilder propertyBuilder = new StringBuilder();

            for (BlockProperty property : block.getPropertyKeys()) {
                if (propertyBuilder.length() > 0) {
                    propertyBuilder.append(",");
                }

                propertyBuilder.append(property.getName())
                            .append("=")
                            .append(block.getValue(property));
            }
            

            String properties = propertyBuilder.toString();

            if (block.getTypeId() == 140) {

                Canary.log.info(
                    "EXTRACT: ID=" + block.getTypeId()
                    + " Data=" + block.getData()
                    + " Properties=" + properties
                    + " Position=" + block.getX() + "," + block.getY() + "," + block.getZ()
                );
            }

            if (block.getTypeId() == 44) {
                Canary.log.info(
                    "SLAB EXTRACT: ID=" + typeId
                    + " Data=" + data
                    + " Properties=" + properties
                    + " Position=" + block.getX()
                    + "," + block.getY()
                    + "," + block.getZ()
                );
            }

            byte[] tileEntityData = null;

            TileEntity tileEntity = block.getTileEntity();
            // Flower pots: read contents directly from the native TileEntity.
            if (block.getTypeId() == 140) {

                net.minecraft.world.World nativeWorld =
                    ((net.canarymod.api.world.CanaryWorld) block.getWorld()).getHandle();

                net.minecraft.tileentity.TileEntity nativeTile =
                    nativeWorld.s(new net.minecraft.util.BlockPos(
                        block.getX(), block.getY(), block.getZ()
                    ));

                if (nativeTile instanceof net.minecraft.tileentity.TileEntityFlowerPot) {

                    net.minecraft.tileentity.TileEntityFlowerPot pot =
                        (net.minecraft.tileentity.TileEntityFlowerPot) nativeTile;

                    net.minecraft.item.Item potItem = pot.b();

                    int contentsId = potItem == null
                        ? -1
                        : net.minecraft.item.Item.b(potItem);

                    properties = "contents_id=" + contentsId
                        + ",legacy_data=" + pot.c();
                }
            }
            

            if (tileEntity != null) {
                try {
                    CompoundTag tag = tileEntity.getDataTag();

                    ByteArrayOutputStream output = new ByteArrayOutputStream();

                    CompressedStreamTools.a(
                        ((CanaryCompoundTag) tag).getHandle(),
                        output
                    );

                    tileEntityData = output.toByteArray();
                    if (block.getTypeId() == 140) {
                        Canary.log.info("NBT for block " + block.getTypeId() + ": " + tag);
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            Canary.log.info(
                "EXTRACT: ID=" + block.getTypeId()
                + " Data=" + block.getData()
                + " Properties=" + properties
                + " Position=" + block.getX()
                + "," + block.getY()
                + "," + block.getZ()
            );

            storedBlocks.add(new StoredBlock(
                relativeX,
                relativeY,
                relativeZ,
                typeId,
                data,
                properties,
                tileEntityData
            ));
        }

        return storedBlocks;
    }

    private void pasteBlocks(Player player, ArrayList<StoredBlock> storedBlocks) {
        int dx = 0;
        int dz = 0;

        switch (player.getCardinalDirection()) {
            case NORTH:     dz = -1; break;
            case NORTHEAST: dx = 1; dz = -1; break;
            case EAST:      dx = 1; break;
            case SOUTHEAST: dx = 1; dz = 1; break;
            case SOUTH:     dz = 1; break;
            case SOUTHWEST: dx = -1; dz = 1; break;
            case WEST:      dx = -1; break;
            case NORTHWEST: dx = -1; dz = -1; break;
            default: return;
        }

        int originX = (int) Math.floor(player.getX()) + dx * 3;
        int originY = (int) Math.floor(player.getY());
        int originZ = (int) Math.floor(player.getZ());

        World world = player.getWorld();

        // Pass 1: Place all blocks.
        for (StoredBlock stored : storedBlocks) {
            //Skip signs, leavers doors, torches, banners, glass pains, and wooden+stone button
            if (stored.getTypeId() == 68 || stored.getTypeId() == 69 || stored.getTypeId() == 193 || stored.getTypeId() == 50 || stored.getTypeId() == 177 || stored.getTypeId() == 160 || stored.getTypeId() == 77 || stored.getTypeId() == 143) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            world.setBlockAt(x, y, z, stored.getTypeId());

            if (stored.getTypeId() == 44) {
                Canary.log.info(
                    "SLAB PASTE INITIAL: ID=" + stored.getTypeId()
                    + " Data=" + stored.getData()
                    + " Properties=" + stored.getProperties()
                    + " Position=" + x + "," + y + "," + z
                );
            }
        }
        

        // Pass 1b: Place wall signs with the correct orientation.
        for (StoredBlock stored : storedBlocks) {
            if (stored.getTypeId() != 68) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            Block block = world.getBlockAt(x, y, z);
            block.setTypeId((short) 68);

            BlockProperty facing = block.getPropertyForName("facing");

            if (facing != null) {
                for (Comparable value : facing.getAllowedValues()) {
                    if (String.valueOf(value).equalsIgnoreCase("east")) {
                        block.setPropertyValue(facing, value);
                        break;
                    }
                }
            }

            block.update();
        }

        // Pass 1c: Place complete doors using Minecraft's native placement method.
        for (StoredBlock stored : storedBlocks) {

            if (stored.getTypeId() != 193 ||
                !stored.getProperties().contains("half=LOWER")) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            // Extract the stored facing direction.
            String facing = "NORTH";

            for (String property : stored.getProperties().split(",")) {
                if (property.startsWith("facing=")) {
                    facing = property.substring("facing=".length());
                    break;
                }
            }

            net.minecraft.util.EnumFacing direction =
                net.minecraft.util.EnumFacing.valueOf(facing);

            net.minecraft.item.ItemDoor.a(
                ((net.canarymod.api.world.CanaryWorld) world).getHandle(),
                new net.minecraft.util.BlockPos(x, y, z),
                direction,
                net.minecraft.init.Blocks.at
            );
        }

        // Pass 1d: Place torches using native Minecraft block states.
        for (StoredBlock stored : storedBlocks) {

            if (stored.getTypeId() != 50) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            String facing = "UP";

            for (String property : stored.getProperties().split(",")) {
                if (property.startsWith("facing=")) {
                    facing = property.substring("facing=".length());
                    break;
                }
            }

            if (facing.equals("TOP")) {
                facing = "UP";
            }
            net.minecraft.util.EnumFacing direction =
                net.minecraft.util.EnumFacing.valueOf(facing);

            net.minecraft.block.state.IBlockState state =
                net.minecraft.init.Blocks.aa.P()
                    .a(net.minecraft.block.BlockTorch.a, direction);

            boolean placed =
                ((net.canarymod.api.world.CanaryWorld) world).getHandle().a(
                    new net.minecraft.util.BlockPos(x, y, z),
                    state,
                    3
                );

            Canary.log.info(
                "NATIVE TORCH PLACEMENT: "
                + x + "," + y + "," + z
                + " facing=" + facing
                + " success=" + placed
            );
        }

        // Pass 1e: Place wall banners using native Minecraft block states.
        net.minecraft.block.BlockBanner bannerBlock =
            (net.minecraft.block.BlockBanner) net.minecraft.block.Block.c(177);

        for (StoredBlock stored : storedBlocks) {

            if (stored.getTypeId() != 177) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            String facing = "NORTH";

            for (String property : stored.getProperties().split(",")) {
                if (property.startsWith("facing=")) {
                    facing = property.substring("facing=".length());
                    break;
                }
            }

            net.minecraft.util.EnumFacing direction =
                net.minecraft.util.EnumFacing.valueOf(facing);

            net.minecraft.block.state.IBlockState bannerState =
                bannerBlock.P().a(
                    net.minecraft.block.BlockBanner.a,
                    direction
                );

            boolean placed =
                ((net.canarymod.api.world.CanaryWorld) world).getHandle().a(
                    new net.minecraft.util.BlockPos(x, y, z),
                    bannerState,
                    3
                );
        }

        // Pass 1f: Restore stained glass pane colors using native metadata.
        net.minecraft.block.BlockStainedGlassPane paneBlock =
            (net.minecraft.block.BlockStainedGlassPane) net.minecraft.block.Block.c(160);

        for (StoredBlock stored : storedBlocks) {

            if (stored.getTypeId() != 160) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            net.minecraft.block.state.IBlockState state =
                paneBlock.a(stored.getData());

            boolean placed =
                ((net.canarymod.api.world.CanaryWorld) world).getHandle().a(
                    new net.minecraft.util.BlockPos(x, y, z),
                    state,
                    3
                );
        }

        // Pass 1g: Place buttons using their extracted native properties.
        for (StoredBlock stored : storedBlocks) {

            if (stored.getTypeId() != 77 &&
                stored.getTypeId() != 143) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            String facing = "UP";
            boolean powered = false;

            for (String property : stored.getProperties().split(",")) {
                if (property.startsWith("facing=")) {
                    facing = property.substring("facing=".length());
                } else if (property.startsWith("powered=")) {
                    powered = Boolean.parseBoolean(
                        property.substring("powered=".length())
                    );
                }
            }

            if (facing.equals("TOP")) {
                facing = "UP";
            } else if (facing.equals("BOTTOM")) {
                facing = "DOWN";
            }

            net.minecraft.block.BlockButton buttonBlock =
                (net.minecraft.block.BlockButton)
                    net.minecraft.block.Block.c(stored.getTypeId());

            net.minecraft.block.state.IBlockState state =
                buttonBlock.P()
                    .a(
                        net.minecraft.block.BlockButton.a,
                        net.minecraft.util.EnumFacing.valueOf(facing)
                    )
                    .a(
                        net.minecraft.block.BlockButton.b,
                        powered
                    );

            boolean placed =
                ((net.canarymod.api.world.CanaryWorld) world).getHandle().a(
                    new net.minecraft.util.BlockPos(x, y, z),
                    state,
                    3
                );
        }

        // Pass 1h: Place levers using their extracted native properties.
        for (StoredBlock stored : storedBlocks) {

            if (stored.getTypeId() != 69) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            String facing = "NORTH";
            boolean powered = false;

            for (String property : stored.getProperties().split(",")) {
                if (property.startsWith("facing=")) {
                    facing = property.substring("facing=".length());
                } else if (property.startsWith("powered=")) {
                    powered = Boolean.parseBoolean(
                        property.substring("powered=".length())
                    );
                }
            }

            net.minecraft.block.BlockLever leverBlock =
                (net.minecraft.block.BlockLever)
                    net.minecraft.block.Block.c(69);

            net.minecraft.block.BlockLever.EnumOrientation orientation =
                net.minecraft.block.BlockLever.EnumOrientation.valueOf(facing);

            net.minecraft.block.state.IBlockState state =
                leverBlock.P()
                    .a(net.minecraft.block.BlockLever.a, orientation)
                    .a(net.minecraft.block.BlockLever.b, powered);

            boolean placed =
                ((net.canarymod.api.world.CanaryWorld) world).getHandle().a(
                    new net.minecraft.util.BlockPos(x, y, z),
                    state,
                    3
                );

            Canary.log.info(
                "LEVER: " + facing + " powered=" + powered
                + " placed=" + placed
                + " at " + x + "," + y + "," + z
            );
        }

        // Pass 1i: Restore flower pot contents.
        net.minecraft.world.World nativeWorld =
            ((net.canarymod.api.world.CanaryWorld) world).getHandle();

        for (StoredBlock stored : storedBlocks) {

            if (stored.getTypeId() != 140) {
                continue;
            }

            int contentsId = -1;
            int legacyData = 0;

            // Read stored flower pot contents.
            for (String property : stored.getProperties().split(",")) {

                if (property.startsWith("contents_id=")) {
                    contentsId = Integer.parseInt(
                        property.substring("contents_id=".length())
                    );

                } else if (property.startsWith("legacy_data=")) {
                    legacyData = Integer.parseInt(
                        property.substring("legacy_data=".length())
                    );
                }
            }

            // Empty flower pot.
            if (contentsId < 0) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            net.minecraft.util.BlockPos pos =
                new net.minecraft.util.BlockPos(x, y, z);

            net.minecraft.item.Item item =
                net.minecraft.item.Item.b(contentsId);

            if (item == null) {
                Canary.log.info(
                    "FLOWER POT: Unknown item ID " + contentsId
                );
                continue;
            }

            // Get the flower pot TileEntity.
            net.minecraft.tileentity.TileEntity tileEntity =
                nativeWorld.s(pos);

            if (!(tileEntity instanceof net.minecraft.tileentity.TileEntityFlowerPot)) {
                Canary.log.info(
                    "FLOWER POT: TileEntity missing at "
                    + x + "," + y + "," + z
                );
                continue;
            }

            net.minecraft.tileentity.TileEntityFlowerPot flowerPot =
                (net.minecraft.tileentity.TileEntityFlowerPot) tileEntity;

            // Restore contents and notify the world.
            flowerPot.a(item, legacyData);
            nativeWorld.h(pos);
        }


        // Pass 2: Restore block properties.
        for (StoredBlock stored : storedBlocks) {
            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            Block block = world.getBlockAt(x, y, z);

            String properties = stored.getProperties();

            if (properties == null || properties.isEmpty()) {
                continue;
            }

            for (String entry : properties.split(",")) {
                String[] parts = entry.split("=", 2);

                if (parts.length != 2) {
                    continue;
                }

                BlockProperty property = block.getPropertyForName(parts[0]);

                if (stored.getTypeId() == 44) {
                    Canary.log.info(
                        "PROPERTY: name=" + parts[0]
                        + " storedValue=" + parts[1]
                        + " property=" + property
                        + " allowedValues=" +
                        (property == null ? "null" : property.getAllowedValues())
                    );
                }

                if (property == null) {
                    continue;
                }

                String storedValue = parts[1].toUpperCase();

                if (parts[0].equals("half")) {
                    if (storedValue.equals("LOWER")) {
                        storedValue = "bottom";
                    } else if (storedValue.equals("UPPER")) {
                        storedValue = "top";
                    }
                }

                if (parts[0].equals("variant")) {
                    if (storedValue.equals("SAND")) {
                        storedValue = "sandstone";
                    } else if (storedValue.equals("NETHERBRICK")) {
                        storedValue = "nether_brick";
                    }
                }

                for (Comparable value : property.getAllowedValues()) {
                    if (String.valueOf(value).equalsIgnoreCase(storedValue)) {
                        block.setPropertyValue(property, value);
                        break;
                    }
                }
            }

            if (stored.getTypeId() == 44) {
                Canary.log.info(
                    "SLAB BEFORE UPDATE: Data=" + block.getData()
                    + " Properties=" + block.getProperties()
                );
            }
            
            block.update();
            if (stored.getTypeId() == 44) {
                Block verify = world.getBlockAt(x, y, z);

                Canary.log.info(
                    "SLAB WORLD VERIFY: Position=" + x + "," + y + "," + z
                    + " Data=" + verify.getData()
                    + " Properties=" + verify.getProperties()
                );
            }
        }

        // Pass 3: Restore TileEntity data.
        for (StoredBlock stored : storedBlocks) {
            byte[] nbtData = stored.getTileEntityData();

            if (nbtData == null) {
                continue;
            }

            int x = originX + stored.getX();
            int y = originY + stored.getY();
            int z = originZ + stored.getZ();

            try {
                CompoundTag tag = new CanaryCompoundTag(
                    CompressedStreamTools.a(
                        new ByteArrayInputStream(nbtData)
                    )
                );

                // Replace original coordinates with destination coordinates.
                tag.put("x", x);
                tag.put("y", y);
                tag.put("z", z);

                TileEntity tileEntity = world.getTileEntityAt(x, y, z);

                if (tileEntity != null) {
                    tileEntity.readFromTag(tag);
                    tileEntity.update();
                }

            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void handleBlockSelection(Block clickedBlock){
        if(this.state == PluginState.ENABLED){
            firstBlock = clickedBlock;
            this.state = PluginState.FIRST_BLOCK_SELECTED;

            String playerMessage = ChatFormat.GOLD + "Startblock" + ChatFormat.DARK_GREEN + " hat die Koordinaten " + 
                ChatFormat.GOLD + firstBlock.getX() + ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + firstBlock.getY() + 
                ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + firstBlock.getZ() + ChatFormat.DARK_GREEN + ".";
            Utils.ShowPlayerMessage(player, FillBlocks.pluginName, playerMessage);

            playerMessage = ChatFormat.DARK_GREEN + "Geben sie den " + ChatFormat.GOLD + "Zielblock" + ChatFormat.DARK_GREEN + " an.";
            Utils.ShowPlayerMessage(player, FillBlocks.pluginName, playerMessage);
        }
        else if(this.state == PluginState.FIRST_BLOCK_SELECTED){
            secondBlock = clickedBlock;
            this.state = PluginState.SECOND_BLOCK_SELECTED;
            
            String playerMessage = ChatFormat.GOLD + "Zielblock" + ChatFormat.DARK_GREEN + " hat die Koordinaten " +
                ChatFormat.GOLD + secondBlock.getX() + ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + secondBlock.getY() +
                ChatFormat.DARK_GREEN + ", " + ChatFormat.GOLD + secondBlock.getZ() + ChatFormat.DARK_GREEN + ".";
            Utils.ShowPlayerMessage(player, FillBlocks.pluginName, playerMessage);
            
            int totalBlocks = Utils.CalculateBlockCountInVolume(firstBlock, secondBlock);
            playerMessage = ChatFormat.DARK_GREEN + "Es wurden " + ChatFormat.GOLD + totalBlocks + ChatFormat.DARK_GREEN + " Bloecke erfasst.";
            Utils.ShowPlayerMessage(player, FillBlocks.pluginName, playerMessage);

            playerMessage = ChatFormat.DARK_GREEN + "Geben sie den " + ChatFormat.GOLD + "BlockTyp" + ChatFormat.DARK_GREEN + 
                " an. Klicken sie hierfür auf den gewünschten Block oder das BlazeRod Item in der Hotbar.";
            Utils.ShowPlayerMessage(player, FillBlocks.pluginName, playerMessage);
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
        String playerMessage = ChatFormat.DARK_GREEN + "Es wurden " + ChatFormat.GOLD + blocksChanged + 
            ChatFormat.DARK_GREEN + " Bloecke durch " + typeString + ChatFormat.DARK_GREEN + 
            " ersetzt. \nFillBlocks ist jetzt " + ChatFormat.GOLD + "deaktiviert" + ChatFormat.DARK_GREEN + ".";
        Utils.ShowPlayerMessage(player, FillBlocks.pluginName, playerMessage);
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
        Utils.ShowPlayerMessage(player, FillBlocks.pluginName, ChatFormat.RED + "Plugin wurde zurueckgesetzt.");
        this.state = PluginState.NOT_ENABLED;
    }

}