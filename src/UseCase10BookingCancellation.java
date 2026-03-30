import java.util.*;

class RoomInventory {
    private Map<String, Integer> rooms = new HashMap<>();

    public RoomInventory() {
        rooms.put("Single", 1);
        rooms.put("Double", 1);
        rooms.put("Suite", 1);
    }

    public void allocateRoom(String roomType) {
        rooms.put(roomType, rooms.get(roomType) - 1);
    }

    public void releaseRoom(String roomType) {
        rooms.put(roomType, rooms.getOrDefault(roomType, 0) + 1);
    }

    public void displayInventory() {
        System.out.println("Current Inventory: " + rooms);
    }
}

class CancellationService {

    // Stack to track rollback order
    private Stack<String> releasedRoomIds;

    // Map reservation ID → room type
    private Map<String, String> reservationRoomTypeMap;

    // Constructor
    public CancellationService() {
        releasedRoomIds = new Stack<>();
        reservationRoomTypeMap = new HashMap<>();
    }

    // Register booking
    public void registerBooking(String reservationId, String roomType) {
        reservationRoomTypeMap.put(reservationId, roomType);
        System.out.println("Booking confirmed: " + reservationId + " -> " + roomType);
    }

    // Cancel booking
    public void cancelBooking(String reservationId, RoomInventory inventory) {

        if (!reservationRoomTypeMap.containsKey(reservationId)) {
            System.out.println("Invalid cancellation: Reservation not found.");
            return;
        }

        String roomType = reservationRoomTypeMap.get(reservationId);

        // Restore inventory
        inventory.releaseRoom(roomType);

        // Push to stack (rollback tracking)
        releasedRoomIds.push(reservationId);

        // Remove booking
        reservationRoomTypeMap.remove(reservationId);

        System.out.println("Cancelled: " + reservationId + " (" + roomType + ")");
    }

    // Show rollback history
    public void showRollbackHistory() {
        System.out.println("Rollback History (LIFO):");

        while (!releasedRoomIds.isEmpty()) {
            System.out.println(releasedRoomIds.pop());
        }
    }
}

public class UseCase10BookingCancellation {

    public static void main(String[] args) {

        System.out.println("Booking Cancellation & Inventory Rollback");

        RoomInventory inventory = new RoomInventory();
        CancellationService service = new CancellationService();

        // Simulate bookings
        service.registerBooking("R1", "Single");
        service.registerBooking("R2", "Double");

        // Allocate rooms
        inventory.allocateRoom("Single");
        inventory.allocateRoom("Double");

        inventory.displayInventory();

        // Cancel bookings
        service.cancelBooking("R1", inventory);
        service.cancelBooking("R2", inventory);

        inventory.displayInventory();

        // Show rollback order
        service.showRollbackHistory();
    }
}