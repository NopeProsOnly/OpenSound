package com.nopeprosonly.opensound;

import java.util.ArrayList;
import java.util.List;

/* JADX INFO: compiled from: MainActivity.java */
/* JADX INFO: loaded from: classes.dex */
class SoundTile {
    public String audioPath;
    public String audioType;
    public List<SoundTile> groupTiles;
    public String id;
    public String imagePath;
    public boolean isGroup;
    public String name;
    public String rawResName;

    public SoundTile() {
        this.isGroup = false;
        this.groupTiles = new ArrayList();
    }

    public SoundTile(String str, String str2, String str3, String str4, String str5, String str6) {
        this.isGroup = false;
        this.groupTiles = new ArrayList();
        this.id = str;
        this.name = str2;
        this.audioType = str3;
        this.rawResName = str4;
        this.audioPath = str5;
        this.imagePath = str6;
        this.isGroup = false;
        this.groupTiles = new ArrayList();
    }
}
