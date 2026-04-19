package thunder.hack.utility.interfaces;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public interface IEntityPos {
    default Vec3d getPos() {
        Entity e = (Entity)(Object)this;
        return new Vec3d(e.getX(), e.getY(), e.getZ());
    }
}
