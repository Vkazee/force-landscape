package forcelandscape;

import arc.Core;
import arc.Events;
import arc.graphics.Texture;
import arc.graphics.Texture.TextureFilter;
import arc.graphics.g2d.TextureRegion;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.style.Drawable;
import arc.util.Log;
import arc.util.Time;
import mindustry.Vars;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.game.EventType.ClientPreConnectEvent;
import mindustry.game.EventType.ClientServerConnectEvent;
import mindustry.game.EventType.PlayEvent;
import mindustry.game.EventType.ResizeEvent;
import mindustry.game.EventType.Trigger;
import mindustry.game.EventType.WorldLoadEvent;
import mindustry.mod.Mod;
import mindustry.mod.Mods.LoadedMod;

public class ForceLandscapeMod extends Mod{
    static final String prefKey = "forcelandscape-manual";
    /** Minimum delay (ms) between portrait checks in the update loop. */
    static final long checkInterval = 750;

    long lastCheck;

    public ForceLandscapeMod(){
        Log.info("ForceLandscapeMod loaded.");

        Events.on(ClientLoadEvent.class, e -> {
            if(enabled()){
                apply(true);
            }

            if(Vars.mobile){
                Drawable icon = loadIcon();

                Vars.ui.settings.addCategory(Core.bundle.get("mod.forcelandscape.category", "Force Landscape"), icon, table -> {
                    table.checkPref(prefKey, false, value -> apply(value));
                });
            }
        });

        //Something else (the game, Android, a server connection) can reset the requested orientation
        //after startup, e.g. when joining multiplayer. Re-assert landscape whenever that happens.
        Events.on(ResizeEvent.class, e -> reassert());
        Events.on(WorldLoadEvent.class, e -> reassert());
        Events.on(PlayEvent.class, e -> reassert());
        Events.on(ClientPreConnectEvent.class, e -> reassert());
        Events.on(ClientServerConnectEvent.class, e -> reassert());

        //Safety net for resets that don't fire any of the events above.
        Events.run(Trigger.update, () -> {
            long now = Time.millis();
            if(now - lastCheck < checkInterval) return;
            lastCheck = now;
            reassert();
        });
    }

    boolean enabled(){
        return Vars.mobile && Core.settings.getBool(prefKey, false);
    }

    /** If the toggle is on but the screen has gone back to portrait, force landscape again. */
    void reassert(){
        if(!enabled() || Core.graphics == null) return;

        if(Core.graphics.getHeight() > Core.graphics.getWidth()){
            apply(true);
        }
    }

    /** Loads icon.png bundled with this mod so it can be used as the settings category icon. */
    Drawable loadIcon(){
        try{
            LoadedMod self = Vars.mods.list().find(m -> m.main == this);
            if(self == null || !self.root.child("icon.png").exists()){
                Log.warn("ForceLandscapeMod: icon.png not found, using default icon.");
                return null;
            }

            Texture tex = new Texture(self.root.child("icon.png"));
            tex.setFilter(TextureFilter.linear);
            return new TextureRegionDrawable(new TextureRegion(tex));
        }catch(Throwable t){
            Log.err("ForceLandscapeMod: failed to load icon", t);
            return null;
        }
    }

    void apply(boolean enabled){
        try{
            if(enabled){
                Vars.platform.beginForceLandscape();
            }else{
                Vars.platform.endForceLandscape();
            }
        }catch(Throwable t){
            Log.err("ForceLandscapeMod: failed to change orientation", t);
        }
    }
}
