package dev.antikiller;

import java.util.*;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.*;
import org.bukkit.event.inventory.*;
import org.bukkit.inventory.*;

final class Dashboard implements Listener {
    private final AntiKiller app;
    Dashboard(AntiKiller app){this.app=app;}

    private static final class Page implements InventoryHolder {
        final Inventory inventory;
        final Map<Integer,UUID> targets=new HashMap<>();
        final int index;
        boolean busy;
        Page(String name,int i){index=i;inventory=Bukkit.createInventory(this,54,name);}
        public Inventory getInventory(){return inventory;}
        void button(int slot,Material material,String name,List<String> lore){
            var item=new ItemStack(material);
            var meta=item.getItemMeta();
            meta.setDisplayName(name);
            meta.setLore(lore);
            item.setItemMeta(meta);
            inventory.setItem(slot,item);
        }
    }

    private double score(Player p){
        return app.data(p).vl.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    void open(Player staff,int index){
        if(!staff.hasPermission("antikiller.staff"))return;
        var players=Bukkit.getOnlinePlayers().stream().filter(staff::canSee)
            .sorted(Comparator.comparingDouble(this::score).reversed().thenComparing(Player::getName)).toList();
        var v=app.violations();
        int last=Math.max(0,(players.size()-1)/45);
        int page=Math.max(0,Math.min(index,last));
        var view=new Page("§3AntiKiller §8• "+(page+1)+"/"+(last+1),page);
        for(int i=page*45;i<Math.min(players.size(),page*45+45);i++){
            Player player=players.get(i);
            var lines=new ArrayList<String>();
            lines.add(String.format(Locale.ROOT,"§7%.1f VL • %d ms • %.1f TPS",score(player),player.getPing(),app.tps()));
            app.data(player).vl.entrySet().stream().sorted(Map.Entry.<String,Double>comparingByValue().reversed()).limit(5)
                .forEach(e->lines.add(String.format(Locale.ROOT,"§e%s §f%.1f",e.getKey(),e.getValue())));
            lines.add("§b"+v.tr(staff,"Left: details • Right: history","ЛКМ: детали • ПКМ: история"));
            view.button(i%45,score(player)>0?Material.ORANGE_DYE:Material.LIME_DYE,"§f"+player.getName(),lines);
            view.targets.put(i%45,player.getUniqueId());
        }
        if(page>0)view.button(45,Material.ARROW,"§b←",List.of());
        view.button(47,Material.BELL,"§b"+v.tr(staff,"Toggle alerts","Переключить уведомления"),List.of());
        view.button(49,Material.CLOCK,"§b"+v.tr(staff,"Refresh","Обновить"),List.of("§7"+v.tr(staff,"Flags require review","Сигналы требуют проверки")));
        view.button(51,Material.BARRIER,"§c"+v.tr(staff,"Close","Закрыть"),List.of());
        if(page<last)view.button(53,Material.ARROW,"§b→",List.of());
        staff.openInventory(view.inventory);
    }
    void close(){
        for(Player p:Bukkit.getOnlinePlayers())if(p.getOpenInventory().getTopInventory().getHolder() instanceof Page)p.closeInventory();
    }
    @EventHandler public void drag(InventoryDragEvent e){
        if(e.getView().getTopInventory().getHolder() instanceof Page)e.setCancelled(true);
    }
    @EventHandler public void click(InventoryClickEvent e){
        if(!(e.getView().getTopInventory().getHolder() instanceof Page view))return;
        e.setCancelled(true);
        int slot=e.getRawSlot();
        boolean history=e.getClick()==ClickType.RIGHT;
        if(view.busy||!(e.getWhoClicked() instanceof Player p)||slot<0||slot>=54||view.inventory.getItem(slot)==null
            ||(!history&&e.getClick()!=ClickType.LEFT))return;
        view.busy=true;
        Bukkit.getScheduler().runTask(app,()->{
            view.busy=false;
            if(!p.isOnline()||p.getOpenInventory().getTopInventory().getHolder()!=view||!p.hasPermission("antikiller.staff"))return;
            if(slot<45){
                var target=Bukkit.getPlayer(view.targets.get(slot));
                p.closeInventory();
                if(target!=null&&p.canSee(target))p.performCommand("antikiller "+(history?"logs ":"info ")+target.getName());
            }else if(slot==51)p.closeInventory();
            else if(slot==47){p.closeInventory();p.performCommand("antikiller alerts");}
            else open(p,view.index+(slot==45?-1:slot==53?1:0));
        });
    }
}

