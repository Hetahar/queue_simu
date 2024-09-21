package simu.model;

import java.util.ArrayList;

public class Waiter {
    private static int i = 0;
    private final int id;
    private boolean isOccupied;
    private static final ArrayList<Waiter> waiterList = new ArrayList<>();

    public Waiter() {
        i++;
        id = i;
        isOccupied = false;
        waiterList.add(this);
    }

    public int getId() {
        return id;
    }

    public boolean isOccupied() {
        return isOccupied;
    }

    //asettaa halutun tilan
    public void setOccupied(boolean occupied) {
        this.isOccupied = occupied;
    }

    public static ArrayList<Waiter> getWaiterList() {
        return waiterList;
    }

    public static Waiter getAvailableWaiter(ArrayList<Waiter> waiters) { //metodi tarjoilijan hakuun
        for (Waiter waiter : waiters) {
            if (!waiter.isOccupied) {
                return waiter;
            }
        }
        return null; //ei vapaata tarjoilijaa, missä otetaan koppi(?)
    }
}
