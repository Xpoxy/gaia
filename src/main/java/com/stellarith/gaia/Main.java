package com.stellarith.gaia;

import com.stellarith.gaia.gui.SimWindow;

public class Main {
    public static void main(String[] args) {
        var win = new SimWindow("senaryo1");
        while (true) {
            win.update();
        }
    }
}
