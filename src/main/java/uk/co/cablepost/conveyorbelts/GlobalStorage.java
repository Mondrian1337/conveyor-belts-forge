package uk.co.cablepost.conveyorbelts;

public class GlobalStorage {
    private static GlobalStorage INSTANCE;

    public ConveyorBelts mainObject;

    private GlobalStorage() {
    }

    public static GlobalStorage getInstance() {
        if(INSTANCE == null) {
            INSTANCE = new GlobalStorage();
        }

        return INSTANCE;
    }
}
