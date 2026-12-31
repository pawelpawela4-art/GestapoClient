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
    HITBOX_OVERLAY("Normal Hitbox");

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
        }
    }
}
