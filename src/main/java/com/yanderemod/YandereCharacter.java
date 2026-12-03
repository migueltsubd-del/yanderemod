package com.yanderemod;

/**
 * Lista de personajes seleccionables.
 * Para agregar uno nuevo: anade una linea aqui y pon su skin 64x64
 * en assets/yanderemod/textures/entity/<id>.png
 */
public enum YandereCharacter {
    YUNO("yuno_gasai", "Yuno Gasai"),
    ZERO_TWO("zero_two", "Zero Two"),
    REM("rem", "Rem"),
    ASUNA("asuna_yuuki", "Asuna Yuuki"),
    MAI("mai_sakurajima", "Mai Sakurajima"),
    KAGUYA("kaguya_shinomiya", "Kaguya Shinomiya"),
    WAGURI("kaoruko_waguri", "Kaoruko Waguri"),
    MINT("mint", "Mint"),
    SINON("sinon", "Sinon"),
    RIAS("rias_gremory", "Rias Gremory"),
    ERA_YUKO("era_yuko", "Era Yuko"),
    MIKU("miku_nakano", "Miku Nakano"),
    MISAKI("misaki_sensei", "Misaki Sensei");

    public final String id;
    public final String displayName;

    YandereCharacter(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public static YandereCharacter byIndex(int index) {
        YandereCharacter[] all = values();
        if (index < 0 || index >= all.length) {
            return all[0];
        }
        return all[index];
    }
}
