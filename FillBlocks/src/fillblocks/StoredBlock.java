package fillblocks;

public class StoredBlock {

    private int x;
    private int y;
    private int z;

    private short typeId;
    private short data;

    private String properties;
    private byte[] tileEntityData;

    public StoredBlock(int x, int y, int z, short typeId, short data,
                       String properties, byte[] tileEntityData) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.typeId = typeId;
        this.data = data;
        this.properties = properties;
        this.tileEntityData = tileEntityData;
    }

    public int getX() { return x; }
    public int getY() { return y; }
    public int getZ() { return z; }

    public short getTypeId() { return typeId; }
    public short getData() { return data; }

    public String getProperties() { return properties; }
    public byte[] getTileEntityData() { return tileEntityData; }
}

