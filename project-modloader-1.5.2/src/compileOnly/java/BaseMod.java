import net.minecraft.client.Minecraft;

public abstract class BaseMod {
    public abstract String getVersion();
    public abstract void load();
    public boolean onTickInGame(float partialTicks, Minecraft minecraft) {
        return false;
    }
}
