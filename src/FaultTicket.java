public class FaultTicket implements Comparable<FaultTicket> {
    private static int nextTicketNo = 1;

    private final int ticketNo;
    private final String neighborhood;
    private final String description;
    private final int priority;

    public FaultTicket(String neighborhood, String description, int priority) {
        if (priority < 1 || priority > 3) {
            throw new IllegalArgumentException("Öncelik 1 ile 3 arasında olmalıdır: " + priority);
        }
        this.ticketNo = nextTicketNo++;
        this.neighborhood = neighborhood;
        this.description = description;
        this.priority = priority;
    }

    public int getTicketNo() {
        return ticketNo;
    }

    public String getNeighborhood() {
        return neighborhood;
    }

    public String getDescription() {
        return description;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public int compareTo(FaultTicket other) {
        int priorityComparison = Integer.compare(this.priority, other.priority);
        if (priorityComparison != 0) {
            return priorityComparison;
        }
        return Integer.compare(this.ticketNo, other.ticketNo);
    }

    @Override
    public String toString() {
        String label = switch (priority) {
            case 1 -> "[ACIL]";
            case 2 -> "[YUKSEK]";
            case 3 -> "[NORMAL]";
            default -> "[BILINMEYEN]";
        };
        return "#" + ticketNo + " " + label + " " + neighborhood + " " + description;
    }
}
