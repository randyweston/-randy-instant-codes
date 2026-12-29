package com.jbntech.automatu.dto;

import android.graphics.drawable.Drawable;

/* JADX INFO: loaded from: classes3.dex */
public class IconMenuDto {
    private Drawable icon;
    private String menuText;

    public IconMenuDto(Drawable icon, String menuText) {
        this.icon = icon;
        this.menuText = menuText;
    }

    public Drawable getIcon() {
        return this.icon;
    }

    public void setIcon(Drawable icon) {
        this.icon = icon;
    }

    public String getMenuText() {
        return this.menuText;
    }

    public void setMenuText(String menuText) {
        this.menuText = menuText;
    }
}
