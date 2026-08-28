package com.x4yi.lethalweaponry.block;
import com.x4yi.lethalweaponry.LethalWeaponry;
import com.x4yi.lethalweaponry.init.ModCreativeTabs;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.IBlockAccess;
import net.minecraft.util.math.AxisAlignedBB;
import java.util.List;
import java.util.ArrayList;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.io.InputStreamReader;
public class BlockLethalForge extends Block {
    public static final String NAME = "lethal_forge";
    private static final List<AxisAlignedBB> AABBS = new ArrayList<>();
    private static AxisAlignedBB FULL_OUTLINE_AABB = new AxisAlignedBB(0, 0, 0, 1, 1, 1);
    static {
        try {
            java.io.InputStream is = LethalWeaponry.class.getResourceAsStream("/assets/lethalweaponry/models/block/lethal_forge.json");
            if (is != null) {
                JsonObject json = new JsonParser().parse(new InputStreamReader(is)).getAsJsonObject();
                JsonArray elements = json.getAsJsonArray("elements");
                double minX = 16, minY = 16, minZ = 16;
                double maxX = 0, maxY = 0, maxZ = 0;
                for (int i = 0; i < elements.size(); i++) {
                    JsonObject elem = elements.get(i).getAsJsonObject();
                    JsonArray from = elem.getAsJsonArray("from");
                    JsonArray to = elem.getAsJsonArray("to");
                    double x1 = from.get(0).getAsDouble() / 16.0;
                    double y1 = from.get(1).getAsDouble() / 16.0;
                    double z1 = from.get(2).getAsDouble() / 16.0;
                    double x2 = to.get(0).getAsDouble() / 16.0;
                    double y2 = to.get(1).getAsDouble() / 16.0;
                    double z2 = to.get(2).getAsDouble() / 16.0;
                    AABBS.add(new AxisAlignedBB(x1, y1, z1, x2, y2, z2));
                    minX = Math.min(minX, x1); minY = Math.min(minY, y1); minZ = Math.min(minZ, z1);
                    maxX = Math.max(maxX, x2); maxY = Math.max(maxY, y2); maxZ = Math.max(maxZ, z2);
                }
                FULL_OUTLINE_AABB = new AxisAlignedBB(minX, minY, minZ, maxX, maxY, maxZ);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    public BlockLethalForge() {
        super(Material.IRON);
        this.setRegistryName(LethalWeaponry.MODID, NAME);
        this.setUnlocalizedName(LethalWeaponry.MODID + "." + NAME);
        this.setHardness(15.0F);
        this.setResistance(1200.0F);
        this.setHarvestLevel("pickaxe", 2);
        this.setCreativeTab(ModCreativeTabs.HAMMERS_UNBOUND);
        this.setSoundType(net.minecraft.block.SoundType.STONE);
        this.setCreativeTab(ModCreativeTabs.HAMMERS_UNBOUND);
    }
    @Override
    public boolean isOpaqueCube(IBlockState state) {
        return false;
    }
    @Override
    public boolean isFullCube(IBlockState state) {
        return false;
    }
    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess source, BlockPos pos) {
        return FULL_OUTLINE_AABB;
    }
    @Override
    public void addCollisionBoxToList(IBlockState state, World worldIn, BlockPos pos, AxisAlignedBB entityBox, List<AxisAlignedBB> collidingBoxes, @Nullable Entity entityIn, boolean isActualState) {
        for (AxisAlignedBB aabb : AABBS) {
            addCollisionBoxToList(pos, entityBox, collidingBoxes, aabb);
        }
    }
    @Override
    @Nullable
    public net.minecraft.util.math.RayTraceResult collisionRayTrace(IBlockState blockState, World worldIn, BlockPos pos, net.minecraft.util.math.Vec3d start, net.minecraft.util.math.Vec3d end) {
        net.minecraft.util.math.RayTraceResult closestResult = null;
        double closestDistance = Double.MAX_VALUE;
        for (AxisAlignedBB aabb : AABBS) {
            net.minecraft.util.math.RayTraceResult result = this.rayTrace(pos, start, end, aabb);
            if (result != null) {
                double distance = result.hitVec.squareDistanceTo(start);
                if (distance < closestDistance) {
                    closestDistance = distance;
                    closestResult = result;
                }
            }
        }
        return closestResult;
    }
    @Override
    public boolean onBlockActivated(World worldIn, BlockPos pos, IBlockState state, EntityPlayer playerIn, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
        if (!worldIn.isRemote) {
            playerIn.openGui(LethalWeaponry.instance, com.x4yi.lethalweaponry.network.ModGuiHandler.HAMMER_FORGE_GUI, worldIn, pos.getX(), pos.getY(), pos.getZ());
        }
        return true;
    }
}