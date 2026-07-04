package forcelandscape;

import arc.Core;
import arc.graphics.Texture;
import arc.graphics.Texture.TextureFilter;
import arc.graphics.g2d.TextureRegion;
import arc.scene.style.TextureRegionDrawable;
import arc.scene.style.Drawable;
import arc.util.Log;
import mindustry.Vars;
import mindustry.game.EventType.ClientLoadEvent;
import mindustry.mod.Mod;
import mindustry.mod.Mods.LoadedMod;

public class ForceLandscapeMod extends Mod{
    static final String prefKey = "forcelandscape-manual";

    public ForceLandscapeMod(){
        Log.info("ForceLandscapeMod loaded.");

        arc.Events.on(ClientLoadEvent.class, e -> {
            if(Core.settings.getBool(prefKey, false)){
                apply(true);
            }

            if(Vars.mobile){
                Drawable icon = loadIcon();

                Vars.ui.settings.addCategory(Core.bundle.get("mod.forcelandscape.category", "Force Landscape"), icon, table -> {
                    table.checkPref(prefKey, false, value -> apply(value));
                });
            }
        });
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
