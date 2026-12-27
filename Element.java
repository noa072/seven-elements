package com.example.elements;

public enum Element {
    FLAME("炎", "紅蓮の輪", "大火柱"),
    TIDE("水", "潮の槍", "癒やしの大潮"),
    GALE("風", "渦巻き", "天つ嵐"),
    STONE("岩", "地割れ", "大地の盾"),
    BOLT("雷", "紫電走り", "雷雲招来"),
    LEAF("草", "蔦縛り", "森の息吹"),
    FROST("氷", "霜の扇", "吹雪の陣");

    public final String label;
    public final String skillName;
    public final String burstName;

    Element(String label, String skillName, String burstName) {
        this.label = label;
        this.skillName = skillName;
        this.burstName = burstName;
    }

    public Element next() {
        return values()[(ordinal() + 1) % values().length];
    }
}
