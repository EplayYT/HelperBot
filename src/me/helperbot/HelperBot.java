package me.helperbot;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.Material;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;

public class HelperBot extends JavaPlugin implements Listener {

    private final Map<String, List<String>> answers = new HashMap<>();
    private final Map<UUID, Long> cooldown = new HashMap<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
        loadAnswers();
    }

    private void loadAnswers() {
        answers.put("market", Arrays.asList("/market ile markete ulas"));
        answers.put("banka", Arrays.asList("/t bank ile banka"));
        answers.put("bank", Arrays.asList("/t bank ile banka"));
        answers.put("para", Arrays.asList("Bakiye: /bal | Gonderme: /pay <oyuncu> <miktar>"));
        answers.put("bakiye", Arrays.asList("Para bakiyesi: /bal"));
        answers.put("bal", Arrays.asList("Para bakiyesi: /bal"));
        answers.put("pay", Arrays.asList("Para gonderme: /pay <oyuncu> <miktar>"));
        answers.put("claim", Arrays.asList("Arazi koruma: /t claim"));
        answers.put("arazi", Arrays.asList("Arazi koruma: /t claim"));
        answers.put("kurallar", Arrays.asList("Kurallar: /kurallar"));
        answers.put("rules", Arrays.asList("Kurallar: /kurallar"));
        answers.put("site", Arrays.asList("Site: /site"));
        answers.put("web", Arrays.asList("Site: /site"));
        answers.put("vip", Arrays.asList("Vip bilgi: /vipbilgi"));
        answers.put("vipbilgi", Arrays.asList("Vip bilgi: /vipbilgi"));
        answers.put("kasalar", Arrays.asList("Kasalar: /warp kasalar"));
        answers.put("kasa", Arrays.asList("Kasalar: /warp kasalar"));
        answers.put("map", Arrays.asList("Harita: /map"));
        answers.put("harita", Arrays.asList("Harita: /map"));
        answers.put("yardım", Arrays.asList("Yardim menusu: /yardım"));
        answers.put("yardim", Arrays.asList("Yardim menusu: /yardım"));
        answers.put("komut", Arrays.asList("Komut listesi: /yardım"));
        answers.put("komutlar", Arrays.asList("Komut listesi: /yardım"));
        answers.put("pvp", Arrays.asList("PVP alani: /warp tanrıalanı"));
        answers.put("tanrıalanı", Arrays.asList("PVP alani: /warp tanrıalanı"));
        answers.put("tanrialani", Arrays.asList("PVP alani: /warp tanrıalanı"));
        answers.put("sure", Arrays.asList("Oynama suresi: /oynamasüresi"));
        answers.put("süre", Arrays.asList("Oynama suresi: /oynamasüresi"));
        answers.put("oynama", Arrays.asList("Oynama suresi: /oynamasüresi"));
        answers.put("oynamasüresi", Arrays.asList("Oynama suresi: /oynamasüresi"));
        answers.put("login", Arrays.asList("Giris: /login | Kayit: /register"));
        answers.put("register", Arrays.asList("Kayit: /register | Giris: /login"));
        answers.put("yardimci", Arrays.asList("Ben rehber botuyum"));
        answers.put("bot", Arrays.asList("Ben rehber botuyum"));
        answers.put("helperbot", Arrays.asList("Yardim icin anahtar kelime yaz veya /yardım"));
        answers.put("sunucu", Arrays.asList("Sunucu bilgileri: /yardım"));
        answers.put("ip", Arrays.asList("Sunucu IP’sini yetkililerden ogren"));
        answers.put("pluginler", Arrays.asList("Ben rehber botuyum, plugin komutu yok"));
        answers.put("destek", Arrays.asList("Destek icin yetkiliye yaz"));
        answers.put("admin", Arrays.asList("Yetkililer yardimci olur"));
        answers.put("op", Arrays.asList("Yetkililer yardimci olur"));
        answers.put("yardim!", Arrays.asList("/yardım menusu"));
        answers.put("yardim?", Arrays.asList("/yardım menusu"));
        answers.put("yardim bot", Arrays.asList("Ben rehber botuyum"));
        answers.put("rehber", Arrays.asList("Ben rehber botuyum"));
        answers.put("yardimci bot", Arrays.asList("Ben rehber botuyum"));
        answers.put("yardimci?", Arrays.asList("Ben rehber botuyum"));
        answers.put("yardimci!", Arrays.asList("Ben rehber botuyum"));
    }

    @EventHandler
    public void onChat(AsyncPlayerChatEvent e) {
        Player p = e.getPlayer();
        String msg = e.getMessage().toLowerCase();

        if (!msg.startsWith("helperbot") && !msg.startsWith("@helperbot")) return;

        if (cooldown.containsKey(p.getUniqueId())
                && System.currentTimeMillis() - cooldown.get(p.getUniqueId()) < 2000) {
            p.sendMessage(ChatColor.RED + "Bekle");
            return;
        }

        cooldown.put(p.getUniqueId(), System.currentTimeMillis());
        e.setCancelled(true);

        String clean = msg.replace("helperbot", "").replace("@helperbot", "").trim();
        String key = findMatch(clean);

        String r = key == null ? "Bu konuda bilgim yok" :
                answers.get(key).get(new Random().nextInt(answers.get(key).size()));

        Bukkit.getScheduler().runTask(this, new Runnable() {
            @Override
            public void run() {
                Bukkit.broadcastMessage(ChatColor.AQUA + "[HelperBot] " + ChatColor.WHITE + r);
            }
        });
    }

    private String findMatch(String input) {
        for (String k : answers.keySet()) {
            if (input.contains(k)) return k;
            if (levenshtein(input, k) <= 2) return k;
        }
        return null;
    }

    private int levenshtein(String a, String b) {
        int[] c = new int[b.length() + 1];
        for (int i = 0; i < c.length; i++) c[i] = i;
        for (int i = 1; i <= a.length(); i++) {
            c[0] = i;
            int nw = i - 1;
            for (int j = 1; j <= b.length(); j++) {
                int x = c[j];
                c[j] = Math.min(1 + Math.min(c[j], c[j - 1]), a.charAt(i - 1) == b.charAt(j - 1) ? nw : nw + 1);
                nw = x;
            }
        }
        return c[b.length()];
    }

    @Override
    public boolean onCommand(CommandSender s, Command c, String l, String[] a) {
        if (!(s instanceof Player)) return true;
        Player p = (Player) s;

        if (c.getName().equalsIgnoreCase("botyardım")) {
            if (!p.isOp()) return true;
            Inventory inv = Bukkit.createInventory(null, 27, "HelperBot");

            inv.setItem(10, guiItem(Material.BOOK, "Market", "/market"));
            inv.setItem(11, guiItem(Material.GOLD_INGOT, "Banka", "/t bank"));
            inv.setItem(12, guiItem(Material.GRASS, "Claim", "/t claim"));
            inv.setItem(13, guiItem(Material.MAP, "Harita", "/map"));
            inv.setItem(14, guiItem(Material.DIAMOND, "Kurallar", "/kurallar"));
            inv.setItem(15, guiItem(Material.EMERALD, "Site", "/site"));
            inv.setItem(16, guiItem(Material.NETHER_STAR, "VIP", "/vipbilgi"));
            inv.setItem(17, guiItem(Material.PLAYER_HEAD, "Spawn", "/spawn"));
            inv.setItem(18, guiItem(Material.TARGET, "Lobi", "/lobi"));
            return true;
        }

        if (c.getName().equalsIgnoreCase("helpplayerlist")) {
            if (!p.isOp()) return true;
            Inventory inv = Bukkit.createInventory(null, 54, "HelperBot");
            for (Player pl : Bukkit.getOnlinePlayers()) {
                inv.addItem(guiItem(Material.SKELETON_SKULL, pl.getName(), "Online"));
            }
            p.openInventory(inv);
            return true;
        }

        return false;
    }

    @EventHandler
    public void onInv(InventoryClickEvent e) {
        if (e.getView().getTitle().contains("HelperBot")) e.setCancelled(true);
    }

    private ItemStack guiItem(Material m, String n, String... l) {
        ItemStack i = new ItemStack(m);
        ItemMeta im = i.getItemMeta();
        if (im != null) {
            im.setDisplayName(ChatColor.GREEN + n);
            im.setLore(Arrays.asList(l));
            i.setItemMeta(im);
        }
        return i;
    }
}