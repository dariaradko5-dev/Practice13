class SynchronizedInventory implements Inventory {
    private int items;

    public SynchronizedInventory(int items) {
        this.items = items;
    }

    @Override
    public synchronized boolean reserve(int amount) {
        if (items >= amount) {
            try { Thread.sleep(1); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }

            items -= amount;
            return true;
        }
        return false;
    }

    @Override
    public synchronized int available() {
        return items;
    }
}
