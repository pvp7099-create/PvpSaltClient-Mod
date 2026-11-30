package com.pvpsalt.client.module;

import com.pvpsalt.client.setting.Setting;

/** Rename the client: the name shown in the menus. Click the value in the GUI and type. */
public class ClientName extends Module {
    private final Setting.Text name = add(new Setting.Text("Client name", "PvpSaltClient"));

    public ClientName() {
        super("Client Name", "Change the name of the client shown in the menus.", Category.LIVE);
        this.enabled = true;
    }

    public String value() { return name.value; }
}
