package thunder.hack.features.modules.client;

import thunder.hack.features.modules.Module;
import thunder.hack.setting.Setting;
import thunder.hack.setting.impl.ColorSetting;

import java.awt.*;

public class ColorGui extends Module {
    public static final Setting<ColorSetting> bgColor      = new Setting<>("Background",  new ColorSetting(new Color(12,  10,  18,  180)));
    public static final Setting<ColorSetting> sideColor    = new Setting<>("Sidebar",     new ColorSetting(new Color(16,  13,  23,  180)));
    public static final Setting<ColorSetting> headColor    = new Setting<>("Header",      new ColorSetting(new Color(16,  13,  23,  180)));
    public static final Setting<ColorSetting> hoverColor   = new Setting<>("Hover",       new ColorSetting(new Color(28,  22,  42,  180)));
    public static final Setting<ColorSetting> accentColor  = new Setting<>("Accent",      new ColorSetting(new Color(71,  0,   117, 255)));
    public static final Setting<ColorSetting> textColor    = new Setting<>("Text",        new ColorSetting(new Color(240, 236, 250, 255)));
    public static final Setting<ColorSetting> dimTextColor = new Setting<>("DimText",     new ColorSetting(new Color(90,  84,  110, 255)));
    public static final Setting<ColorSetting> sepColor     = new Setting<>("Separator",   new ColorSetting(new Color(32,  26,  46,  160)));

    public ColorGui() {
        super("ColorGui", Category.COLORS);
        setEnabled(true);
    }
}
