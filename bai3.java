class TicketPool {
    private String roomId;
    private int tickets;

    public TicketPool(String roomId, int tickets) {
        this.roomId = roomId;
        this.tickets = tickets;
    }

    public String getRoomId() {
        return roomId;
    }

    public boolean takeTicket() {
        if (tickets > 0) {
            tickets--;
            return true;
        }
        return false;
    }

    public void returnTicket() {
        tickets++;
    }
}

class BookingCounter {
    public void sellCombo(String counterName, TicketPool pool1, TicketPool pool2, boolean preventDeadlock) {
        TicketPool lock1 = pool1;
        TicketPool lock2 = pool2;

        if (preventDeadlock && pool1.getRoomId().compareTo(pool2.getRoomId()) > 0) {
            lock1 = pool2;
            lock2 = pool1;
        }

        synchronized (lock1) {
            System.out.println(counterName + ": Đã lấy khóa " + lock1.getRoomId());

            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            System.out.println(counterName + ": Đang chờ khóa " + lock2.getRoomId() + "...");

            synchronized (lock2) {
                boolean got1 = pool1.takeTicket();
                boolean got2 = false;

                if (got1) {
                    got2 = pool2.takeTicket();
                    if (got2) {
                        System.out.println(counterName + " bán combo thành công: " + pool1.getRoomId() + " & " + pool2.getRoomId());
                    } else {
                        pool1.returnTicket();
                        System.out.println(counterName + ": Hết vé " + pool2.getRoomId() + ", trả lại vé " + pool1.getRoomId() + " (Thất bại)");
                    }
                } else {
                    System.out.println(counterName + ": Hết vé " + pool1.getRoomId() + " (Thất bại)");
                }
            }
        }
    }
}

public class Main {
    public static void main(String[] args) throws InterruptedException {
        TicketPool roomA = new TicketPool("Phòng A", 2);
        TicketPool roomB = new TicketPool("Phòng B", 2);
        BookingCounter counter = new BookingCounter();

        boolean PREVENT_DEADLOCK = true;

        System.out.println("=== BẮT ĐẦU GIAO DỊCH ===");

        Thread t1 = new Thread(() -> counter.sellCombo("Quầy 1", roomA, roomB, PREVENT_DEADLOCK));
        Thread t2 = new Thread(() -> counter.sellCombo("Quầy 2", roomB, roomA, PREVENT_DEADLOCK));

        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("=== HỆ THỐNG HOẠT ĐỘNG ỔN ĐỊNH - KHÔNG BỊ TREO ===");
    }
}