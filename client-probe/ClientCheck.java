package probe;
public class ClientCheck implements net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint {
 public void onPreLaunch(){
 try {
 for(String name:new String[]{"net.minecraft.world.item.Item","net.minecraft.world.item.ShieldItem","net.minecraft.world.item.CrossbowItem","net.minecraft.world.inventory.SmithingMenu","com.iamkaf.bonded.client.HUD","com.iamkaf.bonded.fabric.client.BondedFabricClient"}){
 Class.forName(name,false,getClass().getClassLoader());
 System.out.println("PASS "+name);
 }
 }catch(Throwable e){e.printStackTrace();System.exit(1);}
 System.exit(0);
 }
}
