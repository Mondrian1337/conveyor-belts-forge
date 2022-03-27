package uk.co.cablepost.conveyorbelts;

public class GlobalStorage {
    private static GlobalStorage INSTANCE;

    //=== GLOBAL VARS ===

    public String globalString1;

    //===================

    private GlobalStorage() {
    }

    public static GlobalStorage getInstance() {
        if(INSTANCE == null) {
            INSTANCE = new GlobalStorage();
        }

        return INSTANCE;
    }
}
