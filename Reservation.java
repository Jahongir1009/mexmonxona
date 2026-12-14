public class Reservation {
    private Room room;
    private Customer customer;
    private int nights;

    public Reservation(Room room, Customer customer, int nights) {
        this.room = room;
        this.customer = customer;
        this.nights = nights;
        this.room.book();
    }

    public double calculateTotalCost() {
        return room.getPricePerNight() * nights;
    }

    public void cancel() {
        room.release();
    }

    public Room getRoom() {
        return room;
    }

    public Customer getCustomer() {
        return customer;
    }

    public int getNights() {
        return nights;
    }
}
