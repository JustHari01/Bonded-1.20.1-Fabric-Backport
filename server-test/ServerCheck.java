package probe;
import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.world.item.*;
import net.minecraft.nbt.CompoundTag;
import com.iamkaf.bonded.Bonded;
import com.iamkaf.bonded.leveling.GearManager;
import com.iamkaf.bonded.registry.DataComponents;
public class ServerCheck implements DedicatedServerModInitializer {
 public void onInitializeServer(){
 ServerLifecycleEvents.SERVER_STARTED.register(s->{
 for(String name:new String[]{"tool_bench","repair_bench"})if(s.getRecipeManager().byKey(Bonded.resource(name)).isEmpty())throw new AssertionError(name);
 for(Item i:new Item[]{Items.IRON_PICKAXE,Items.IRON_SWORD,Items.BOW,Items.IRON_CHESTPLATE,Items.SHEARS,Items.SHIELD}){
 var stack=Bonded.GEAR.initComponent(new ItemStack(i));
 if(!Bonded.GEAR.isGear(stack))throw new AssertionError("gear "+i);
 var field=DataComponents.ITEM_LEVEL_CONTAINER;
 var c=field.read(stack).addBond(2000);
 field.write(stack,c);
 for(int n=0;n<2;n++)GearManager.bondBonusRegistry.applyBonuses(stack,Bonded.GEAR.getLeveler(stack),c);
 var copy=ItemStack.of(stack.save(new CompoundTag()));
 if(field.read(copy).getBond()!=2000 || copy.getMaxDamage()!=i.getMaxDamage()+150)throw new AssertionError("save "+i+" "+copy.getMaxDamage());
 if(i==Items.IRON_PICKAXE) {
 var stone=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
 if(copy.getDestroySpeed(stone)!=new ItemStack(i).getDestroySpeed(stone)+2)throw new AssertionError("dig speed");
 var upgraded=Bonded.GEAR.getLeveler(copy).transmuteUpgrade(copy);
 if(!upgraded.is(Items.DIAMOND_PICKAXE)||field.read(upgraded).getBond()!=2000||upgraded.getMaxDamage()!=Items.DIAMOND_PICKAXE.getMaxDamage()+150)throw new AssertionError("upgrade");
 }
 if(i==Items.IRON_SWORD||i==Items.IRON_CHESTPLATE) {
 var slot=i==Items.IRON_SWORD?net.minecraft.world.entity.EquipmentSlot.MAINHAND:net.minecraft.world.entity.EquipmentSlot.CHEST;
 var mods=copy.getAttributeModifiers(slot).values().stream().filter(m->m.getName().startsWith("bonded:")).toList();
 if(mods.size()!=1||mods.get(0).getAmount()!=2)throw new AssertionError("attribute "+i+mods);
 }
 int start=field.read(copy).getLevel();
 if(!Bonded.GEAR.giveItemExperience(copy,field.read(copy).getMaxExperience())||field.read(copy).getLevel()!=start+1)throw new AssertionError("level "+i);
 System.out.println("PASS "+i+" NBT and durability");
 }
 });
 }
}
