package pl.cheaty;

public enum Module {
    HITBOX("Hitbox"),
    AUTO_DRIPSTONE("Auto Dripstone"),
    FAST_PLACE("Fast Place"),
    TRACERS("Tracery"),
    NAME_TAGS("Name Tags"),
    NO_PUSH("No Push"),
    PLAYERS_ONLY("Tylko gracze"),
    TRANSPARENT("Przezroczyste GUI"),
    ESP("ESP"),
    ANTY_WLOTKA("Anty Wlotka"),
    AIR_STUCK("Air Stuck"),
    HITBOX_OVERLAY("Normal Hitbox"),
    ARRAY_LIST("ArrayList"),
    CHAT_FILTER("Chat Filter"),
    BLOCK_ESP("BlockESP"),
    COBWEB_PLACER("CobwebPlacer"),
    CRYSTAL_OPTIMIZER("Crystal Optimizer"),
    ANTY_KOSTKA("Anty Kostka");

    public final String label;

    Module(String label) {
        this.label = label;
    }

    public boolean isOn() {
        Config c = Cheaty.config;
        return switch (this) {
            case HITBOX -> c.hitbox;
            case AUTO_DRIPSTONE -> c.autoDripstone;
            case FAST_PLACE -> c.fastPlace;
            case TRACERS -> c.tracers;
            case NAME_TAGS -> c.nameTags;
            case NO_PUSH -> c.noPush;
            case PLAYERS_ONLY -> c.playersOnly;
            case TRANSPARENT -> c.transparent;
            case ESP -> c.esp;
            case ANTY_WLOTKA -> c.antyWlotka;
            case AIR_STUCK -> c.airStuck;
            case HITBOX_OVERLAY -> c.hitboxOverlay;
            case ARRAY_LIST -> c.arrayList;
            case CHAT_FILTER -> c.chatFilter;
            case BLOCK_ESP -> c.blockEsp;
            case COBWEB_PLACER -> c.cobwebPlacer;
            case CRYSTAL_OPTIMIZER -> c.crystalOptimizer;
            case ANTY_KOSTKA -> c.antyKostka;
        };
    }

    public void toggle() {
        Config c = Cheaty.config;
        switch (this) {
            case HITBOX -> c.hitbox = !c.hitbox;
            case AUTO_DRIPSTONE -> c.autoDripstone = !c.autoDripstone;
            case FAST_PLACE -> c.fastPlace = !c.fastPlace;
            case TRACERS -> c.tracers = !c.tracers;
            case NAME_TAGS -> c.nameTags = !c.nameTags;
            case NO_PUSH -> c.noPush = !c.noPush;
            case PLAYERS_ONLY -> c.playersOnly = !c.playersOnly;
            case TRANSPARENT -> c.transparent = !c.transparent;
            case ESP -> c.esp = !c.esp;
            case ANTY_WLOTKA -> c.antyWlotka = !c.antyWlotka;
            case AIR_STUCK -> c.airStuck = !c.airStuck;
            case HITBOX_OVERLAY -> c.hitboxOverlay = !c.hitboxOverlay;
            case ARRAY_LIST -> c.arrayList = !c.arrayList;
            case CHAT_FILTER -> c.chatFilter = !c.chatFilter;
            case BLOCK_ESP -> c.blockEsp = !c.blockEsp;
            case COBWEB_PLACER -> c.cobwebPlacer = !c.cobwebPlacer;
            case CRYSTAL_OPTIMIZER -> c.crystalOptimizer = !c.crystalOptimizer;
            case ANTY_KOSTKA -> c.antyKostka = !c.antyKostka;
        }
    }
}
