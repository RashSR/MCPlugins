package utils;
import net.canarymod.api.entity.living.humanoid.Player;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import com.pragprog.ahmine.ez.EZPlugin;
import net.canarymod.Canary;
import net.canarymod.chat.ChatFormat;
import net.canarymod.api.world.position.Location;
import net.canarymod.api.inventory.Item;
import net.canarymod.api.world.blocks.Block;
import net.canarymod.api.world.blocks.BlockType;
import net.canarymod.api.scoreboard.*;
import net.canarymod.api.world.effects.SoundEffect;
import net.canarymod.api.world.blocks.Sign;
import net.canarymod.api.world.World;
import net.canarymod.api.world.position.Position;
import net.canarymod.api.potion.PotionEffect;
import net.canarymod.api.potion.PotionEffectType;
import net.canarymod.api.factory.PotionFactory;
import net.canarymod.api.world.effects.Particle;

public class Utils extends EZPlugin{
  
  public static int SURVIVAL_MODE = 0;
  public static int CREATIVE_MODE = 1;
  public static int ADVENTURE_MODE = 2;
  public static int SPECTATOR_MODE = 3;

  public static final int TICKS_PER_SECOND = 20;
  
  public static final String EVENT_FILE_PATH = new File(System.getProperty("user.dir"), "config/events.txt").getAbsolutePath();

  public static Location HubLocation = new Location(251, 71, 262);
  public static Location ZombieLocation = new Location(256, 71, 546);
  public static Location quidditchHubLocation = new Location(HubLocation.getWorld(), 246.5, 53, 268.5, 0f, -90f);
  public static Location Location1vs1 = new Location(107, 151, 309);
  public static Location BuildItLocation = new Location(93, 79, 327);
  public static Location CityLocation = new Location(4928, 64, 4899);
  public static Location QuidditchFieldLocation = new Location(163, 130, 309);
  public static Location NetherMapLocation = new Location(163, 149, 364);
  public static Location ChristmasMapLocation = new Location(207, 135, 309);
  public static Location ShriekingShackLocation = new Location(145, 157, 276);
  public static Location SnowMapLocation = new Location(29, 108, 232);
  public static Location PressurePlate1vs1SoupKitLocation = new Location(107, 151, 303);
  public static Location PressurePlateHubTo1vs1Location = new Location(243, 71, 266);
  public static Location PressurePlateHubToDNALocation = new Location(244, 71, 258);
  public static Location PressurePlateDNAToHubLocation = new Location(267, 18, 199);

  public static Integer CalculateDistanceBetweenPlayers(Player sir, Player butler){
    double xs = sir.getX();
    double ys = sir.getY();
    double zs = sir.getZ();
    double xb = butler.getX();
    double yb = butler.getY();
    double zb = butler.getZ();
    double d = Math.sqrt((xs - xb)*(xs - xb) + (ys - yb)*(ys - yb) + (zs - zb)*(zs - zb));
    int distance = (int)d;
    return distance;
  }

  //TODO: set [] around pluginName here 
  public static void BroadcastServerMessage(String pluginName, String message){
      String plugin = ChatFormat.DARK_AQUA + pluginName;
      String serverMessage = plugin + " " + ChatFormat.DARK_GREEN + message;
      Canary.instance().getServer().broadcastMessage(serverMessage);
  }

  public static void ShowPlayerMessage(Player player, String pluginName, String message){
    String plugin = ChatFormat.DARK_AQUA + pluginName;
    String playerMessage = plugin + " " + ChatFormat.DARK_GREEN + message;
    player.message(playerMessage);
  }

  public static void BroadcastWrongArgumentLengthMessage(String pluginName){
    String serverMessage = ChatFormat.DARK_GREEN + "Falsche Anzahl an Argumenten!";
    Utils.BroadcastServerMessage(pluginName, serverMessage);
  }

  public static int CalculateBlockCountInVolume(Block startBlock, Block endBlock){
    int xmin = Math.min(startBlock.getX(), endBlock.getX());
    int xmax = Math.max(startBlock.getX(), endBlock.getX());
    int ymin = Math.min(startBlock.getY(), endBlock.getY());
    int ymax = Math.max(startBlock.getY(), endBlock.getY());
    int zmin = Math.min(startBlock.getZ(), endBlock.getZ());
    int zmax = Math.max(startBlock.getZ(), endBlock.getZ());

    int totalBlocks = 0;
    for(int x = xmin; x <= xmax; x++){
      for(int y = ymin; y <= ymax; y++){
        for(int z = zmin; z <= zmax; z++){
          totalBlocks = totalBlocks + 1;
          Location loc = new Location(x, y, z);
        }
      }
    }

    return totalBlocks;
  }

  public static void ClearPlayerInventory(Player player){
    player.getInventory().clearInventory();
    removeArmorFromInventory(player);
  }

  private static void removeArmorFromInventory(Player player){
    removeItemIfNotNull(player, player.getInventory().getBootsSlot());
    removeItemIfNotNull(player, player.getInventory().getLeggingsSlot());
    removeItemIfNotNull(player, player.getInventory().getChestplateSlot());
    removeItemIfNotNull(player, player.getInventory().getHelmetSlot());
  }

  private static void removeItemIfNotNull(Player player, Item item){
    if(item != null)
      player.getInventory().removeItem(item);
  }

  public static int GetYear() {
    DateFormat dateFormat = new SimpleDateFormat("yyyy");
    Date date = new Date();
    return Integer.parseInt(dateFormat.format(date)); 
  }

	public static int getMonth(){
    DateFormat dateFormat = new SimpleDateFormat("MM");
    Date date = new Date();
		return Integer.parseInt(dateFormat.format(date));
	}

	public static int getDay(){
    DateFormat dateFormat = new SimpleDateFormat("dd");
    Date date = new Date();
    return Integer.parseInt(dateFormat.format(date));
	}

  public static void WriteToEventFile(ServerEventType eventType){
    File file = new File(EVENT_FILE_PATH);
    try{
      if (file.createNewFile()){
        logger.info("[FileLoader] File wurde erstellt!");
      }else {
        logger.info("[FileWriter] File bereits vorhanden!");
      }

      FileWriter fw = new FileWriter(EVENT_FILE_PATH);
      BufferedWriter bw = new BufferedWriter(fw);
      bw.write(eventType.toString());
      bw.close();
    }catch(Exception e){
      logger.info("[FileWriter] Unhandled IO-Exception.");
    }
  }

  public static ServerEventType GetCurrentEvent(){
    try {
      String content = Files.readString(Paths.get(EVENT_FILE_PATH));
      return ServerEventType.valueOf(content);
    } 
    catch (IOException | IllegalArgumentException e) {
      return ServerEventType.NONE;
    }
  }

  public static void RefreshInventroyFromPlayer(Player player){
    //Is needed to update the Inventory
    Canary.getServer().consoleCommand("clear " + player.getDisplayName() + " minecraft:dirt 0 0");
  }

  public static double CalculateDistanceBetweenLocations(Location firstLocation, Location secondLocation) {
    double centerX = firstLocation.getX();
    double centerY = firstLocation.getY();
    double centerZ = firstLocation.getZ();

    double dx = centerX - secondLocation.getX();
    double dy = centerY - secondLocation.getY();
    double dz = centerZ - secondLocation.getZ();

    return Math.sqrt(dx * dx + dy * dy + dz * dz);
  }

  public static void clearScoreboard(Scoreboard scoreboard,  ScoreboardTimerTask timerTask, ScoreObjective objective){
    Canary.getServer().removeSynchronousTask(timerTask);

    //make it invisible
    scoreboard.clearScoreboardPosition(ScorePosition.SIDEBAR);

    List<Score> scores = scoreboard.getAllScores();
    for(Score s : scores){
      scoreboard.removeScore(s.getName(), objective);
    }
    scoreboard.removeScoreObjective(objective);
  }

  public static void playSoundAtLocation(Location loc, SoundEffect.Type soundType, float volume, float pitch){
    SoundEffect sound = new SoundEffect(soundType, loc.getX(), loc.getY(), loc.getZ(), volume, pitch);
    loc.getWorld().playSound(sound);
  }

  public static void setPlayerLevel(Player player, int targetLevel){
    if(targetLevel < 0)
      targetLevel = 0;
    
    player.removeExperience(player.getExperience());
    player.setLevel(0);

    int totalExp = getTotalExpForLevel(targetLevel);

    player.addExperience(totalExp);
	}

  private static int getTotalExpForLevel(int level){
    if(level <= 16)
      return level * level + 6 * level;
    else if(level <= 31)
      return (int)(2.5 * level * level - 40.5 * level + 360);

    return (int)(4.5 * level * level - 162.5 * level + 2220);
  }

  public static Location GetRandomLocationInsideVolume(Location startLocation, Location endLocation){
    double x = startLocation.getX() + Math.random() * (endLocation.getX() - startLocation.getX());
    double y = startLocation.getY() + Math.random() * (endLocation.getY() - startLocation.getY());
    double z = startLocation.getZ() + Math.random() * (endLocation.getZ() - startLocation.getZ());

    Location randomLocation = new Location((int)x, (int)y, (int)z);
    return randomLocation;
  }

  public static boolean IsInsideVolume(Location corner1, Location corner2, Location point) {
    double minX = Math.min(corner1.getX(), corner2.getX());
    double maxX = Math.max(corner1.getX(), corner2.getX());
    double minY = Math.min(corner1.getY(), corner2.getY());
    double maxY = Math.max(corner1.getY(), corner2.getY());
    double minZ = Math.min(corner1.getZ(), corner2.getZ());
    double maxZ = Math.max(corner1.getZ(), corner2.getZ());

    double px = point.getX();
    double py = point.getY();
    double pz = point.getZ();
    return px >= minX && px <= maxX && py >= minY && py <= maxY && pz >= minZ && pz <= maxZ;
  }

  public static void UpdateSignText(Location loc, String[] text){
    World world = loc.getWorld();
    Block block = world.getBlockAt(loc);
    Sign sign = (Sign)block.getTileEntity();

    //Canary signs are very buggy in 1.8 -> use server commands
    for (int i = 1; i <= 4; i++) {
      if(text[i-1] != null && !text[i-1].isEmpty())
        updateSignLine(i, loc, text[i-1]);
    }
  }

  private static void updateSignLine(int index, Location loc, String text){ 
    //for some reason it does not work if the string has a normal space -> replace with ASCII space character
    String safeText = text.replace(" ", "\\u0020");
    String jsonText = "{\"text\":\"" + safeText + "\"}";
    String command = "blockdata " + (int) loc.getX() + " "  + (int) loc.getY() + " " + (int) loc.getZ() + " "
        + "{Text" + index + ":\"" + jsonText.replace("\"", "\\\"") + "\"}";
    Canary.getServer().consoleCommand(command);
  }

  public static Position ConvertLocationToPosition(Location loc){
    return new Position((int)loc.getX(), (int)loc.getY(), (int)loc.getZ());
  }

  //This converts passed seoconds to a string like (hh:)mm:ss (hh is optional)
  public static String FormatSecondsPassedIntoString(int passedSeconds){
    String result = "";

    int hours = 0; 
    int mySeconds = passedSeconds;
    while(mySeconds >= 3600){
        mySeconds -= 3600;
        hours++;
    }

    if(hours > 0){
        if(hours < 10)
            result += "0";
    
        result += hours + ":";
    }
    
    int minutes = 0;
    while(mySeconds >= 60){
        mySeconds -= 60;
        minutes++;
    }
    
    //Add leading zero for mm:ss
    if(minutes < 10)
        result += "0";

    result += minutes + ":";

    if(mySeconds < 10)
        result += "0";

    result += mySeconds;
    return result;
  }

  public static int ReformatSecondsPassedIntoInt(String passedSeconds){
    //This is in format mm:ss -> TODO: expand to support hh:mm:ss
    String[] parts = passedSeconds.split(":");
    String minutes = parts[0];
    String seconds = parts[1];

    int totalSeconds = Integer.parseInt(minutes) * 60 + Integer.parseInt(seconds);
    return totalSeconds;
  }

  public static void GivePlayerSpeedEffect(Player player, int durationInSeconds, int effectLevel){
    PotionFactory factory = Canary.factory().getPotionFactory();
    PotionEffect speedEffect = factory.newPotionEffect(PotionEffectType.MOVESPEED, durationInSeconds * TICKS_PER_SECOND, effectLevel);
    player.addPotionEffect(speedEffect);
  }

  public static void SpawnParticleAroundLocation(Location loc, Particle.Type type){
    //from the center of the block +- 0.8 offset
    double offsetX = 0.5 + (Math.random() - 0.5) * 1.6;
    double offsetY = 0.5 + (Math.random() - 0.5) * 1.6;
    double offsetZ = 0.5 + (Math.random() - 0.5) * 1.6;

    Particle particle = new Particle(loc.getX() + offsetX, loc.getY() + offsetY, loc.getZ() + offsetZ, type);
    loc.getWorld().spawnParticle(particle);
  }

  public static String ShortenMapName(String mapName, int maxLength) {
    if(mapName == null)
        return "";

    if(mapName.length() <= maxLength)
        return mapName;
    
    String[] parts = mapName.split("_");
    for(int i = 0; i < parts.length; i++)
      if(parts[i].length() <= maxLength)
        return parts[i];
    
    return mapName.substring(0, maxLength);
  }

  public static int CalculateHeightDifference(Location loc1, Location loc2){
    int height1 = (int)loc1.getY();
    int height2 = (int)loc2.getY();
    int heightDifference = height2 - height1;
    return heightDifference;
  }

  //There is no method to check 1.8 BlockTypes
  public static boolean IsWhiteStainedGlass(Block block){
    if(block.getType().toString().equalsIgnoreCase("net.canarymod.api.world.blocks.BlockType@37d80bb3"))
      return true;

    return false;
  }

  public static List<Block> GetSurroundingBlocks(Location location){
    World world = location.getWorld();
    Block block = world.getBlockAt((int)location.getX(), (int)location.getY(), (int)location.getZ());
    return GetSurroundingBlocks(block);
  }

  public static List<Block> GetSurroundingBlocks(Block block) {
    World world = block.getWorld();
    int x = block.getX();
    int y = block.getY();
    int z = block.getZ();

    List<Block> list = new ArrayList<>();

    for (int dx = -1; dx <= 1; dx++) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dz = -1; dz <= 1; dz++) {
                if (dx == 0 && dy == 0 && dz == 0) continue;
                list.add(world.getBlockAt(x + dx, y + dy, z + dz));
            }
        }
    }

    return list;
  }

  public static List<BlockType> GetPrideBlockTypes(){
    List<BlockType> prideBlockTypes = new ArrayList<>();

    prideBlockTypes.add(BlockType.WoolRed);
    prideBlockTypes.add(BlockType.WoolOrange);
    prideBlockTypes.add(BlockType.WoolYellow);
    prideBlockTypes.add(BlockType.WoolLightGreen);
    prideBlockTypes.add(BlockType.WoolLightBlue);
    prideBlockTypes.add(BlockType.WoolBlue);
    prideBlockTypes.add(BlockType.WoolPurple);
    prideBlockTypes.add(BlockType.WoolMagenta);

    return prideBlockTypes;
  }

  public static Location GetLocationBelowPlayer(Player player){
    Location location = player.getLocation();
    Location locationBelowPlayer = new Location(location.getX(), location.getY() - 1, location.getZ());
    return locationBelowPlayer;
  }

  public static void RemoveExperienceFromPlayer(Player player){
    player.removeExperience(player.getExperience());
    //Sometimes all experience except for one level is removed -> Canary bug
    Canary.getServer().consoleCommand("xp -1L " + player.getDisplayName());
  }
}