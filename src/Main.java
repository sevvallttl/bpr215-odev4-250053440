import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.TreeMap;

public class Main {
    private static final String SARAY = "Saray";
    private static final String KADIPASA = "Kadıpaşa";
    private static final String OBA = "Oba";
    private static final String CIKCILLI = "Cikcilli";
    private static final String TOSMUR = "Tosmur";
    private static final String KESTEL = "Kestel";
    private static final String MAHMUTLAR = "Mahmutlar";
    private static final String KONAKLI = "Konaklı";
    private static final String TURKLER = "Türkler";
    private static final String AVSALLAR = "Avsallar";

    public static void main(String[] args) {
        System.out.println("BPR215 Ödev 4 | Şevval Tutal | 250053440");
        System.out.println();

        // 1. Günün 8 talebini oluştur ve listede sakla
        List<FaultTicket> tickets = new ArrayList<>();
        tickets.add(new FaultTicket(KESTEL, "Trafo arızası", 1));
        tickets.add(new FaultTicket(OBA, "Sokak lambası yanmıyor", 3));
        tickets.add(new FaultTicket(AVSALLAR, "Su borusu patladı", 1));
        tickets.add(new FaultTicket(TOSMUR, "Elektrik kesintisi", 2));
        tickets.add(new FaultTicket(KONAKLI, "Sinyal direği eğildi", 2));
        tickets.add(new FaultTicket(MAHMUTLAR, "Kablo koptu", 1));
        tickets.add(new FaultTicket(CIKCILLI, "Sayaç arızası", 3));
        tickets.add(new FaultTicket(TURKLER, "Pano yangını riski", 1));

        // 2. Heap deneyi: MinHeap ve PriorityQueue karşılaştırması
        MinHeap<FaultTicket> comparisonHeap = new MinHeap<>();
        Queue<FaultTicket> javaPriorityQueue = new PriorityQueue<>();
        for (FaultTicket ticket : tickets) {
            comparisonHeap.insert(ticket);
            javaPriorityQueue.add(ticket);
        }

        System.out.println("=== Heap Deneyi (MinHeap vs PriorityQueue) ===");
        boolean allMatch = true;
        while (!comparisonHeap.isEmpty() && !javaPriorityQueue.isEmpty()) {
            FaultTicket heapTicket = comparisonHeap.removeMin();
            FaultTicket pqTicket = javaPriorityQueue.poll();
            System.out.println("MinHeap: " + heapTicket + "  |  PriorityQueue: " + pqTicket);
            if (!heapTicket.equals(pqTicket)) {
                allMatch = false;
            }
        }
        System.out.println("Sıralar tamamen aynı mı? " + (allMatch ? "Evet" : "Hayır"));
        System.out.println();

        // Simülasyon için aynı 8 nesneyi yeni heap'e tekrar ekle
        MinHeap<FaultTicket> dispatchHeap = new MinHeap<>();
        for (FaultTicket ticket : tickets) {
            dispatchHeap.insert(ticket);
        }

        // 3. Mahalle grafını kur
        NeighborhoodGraph graph = buildGraph();

        System.out.println("=== Graf Gezinmeleri ve İlk En Kısa Yollar ===");
        System.out.println("Saray BFS sırası: " + graph.bfsOrder(SARAY));
        System.out.println("Saray DFS sırası: " + graph.dfsOrder(SARAY));
        System.out.println("Saray -> Mahmutlar en kısa yol: " + graph.shortestPath(SARAY, MAHMUTLAR));
        System.out.println("Saray -> Avsallar en kısa yol: " + graph.shortestPath(SARAY, AVSALLAR));
        System.out.println();

        // 4. Saha ekibi simülasyonu
        System.out.println("=== Günlük Simülasyon ===");
        String currentLocation = SARAY;
        int totalRoadsTraveled = 0;
        int completedCount = 0;
        List<FaultTicket> postponedTickets = new ArrayList<>();
        Map<Integer, Integer> priorityCounts = new TreeMap<>();

        while (!dispatchHeap.isEmpty()) {
            FaultTicket currentTicket = dispatchHeap.removeMin();
            priorityCounts.put(
                    currentTicket.getPriority(),
                    priorityCounts.getOrDefault(currentTicket.getPriority(), 0) + 1
            );

            List<String> route = graph.shortestPath(currentLocation, currentTicket.getNeighborhood());
            if (route.isEmpty()) {
                System.out.println(currentTicket + " -> " + currentLocation + " konumundan ulaşılamıyor, ertelendi.");
                postponedTickets.add(currentTicket);
            } else {
                int roadCount = route.size() - 1;
                totalRoadsTraveled += roadCount;
                System.out.println(currentTicket + " | Rota: " + route + " (" + roadCount + " yol)");
                currentLocation = currentTicket.getNeighborhood();
                completedCount++;

                // İlk talep tamamlandıktan hemen sonra yol kapanmaları
                if (completedCount == 1) {
                    graph.removeRoad(TURKLER, AVSALLAR);
                    graph.removeRoad(CIKCILLI, KESTEL);
                    System.out.println(">> DUYURU: Türkler - Avsallar ve Cikcilli - Kestel yolları kapandı.");
                    System.out.println(">> Kapanma sonrası Saray -> Mahmutlar en kısa yol: "
                            + graph.shortestPath(SARAY, MAHMUTLAR));
                }
            }
        }
        System.out.println();

        // 5. Gün sonu özeti
        System.out.println("=== Gün Sonu Özeti ===");
        System.out.println("Toplam geçilen yol sayısı: " + totalRoadsTraveled);
        System.out.println("Ertelenen talepler (" + postponedTickets.size() + "):");
        for (FaultTicket postponed : postponedTickets) {
            System.out.println("  - " + postponed);
        }
        System.out.println("Önceliklere göre talep sayıları:");
        for (Map.Entry<Integer, Integer> entry : priorityCounts.entrySet()) {
            System.out.println("  Öncelik " + entry.getKey() + ": " + entry.getValue() + " talep");
        }
    }

    private static NeighborhoodGraph buildGraph() {
        NeighborhoodGraph graph = new NeighborhoodGraph();

        // Mahalleleri verilen sırayla ekle
        graph.addNeighborhood(SARAY);
        graph.addNeighborhood(KADIPASA);
        graph.addNeighborhood(OBA);
        graph.addNeighborhood(CIKCILLI);
        graph.addNeighborhood(TOSMUR);
        graph.addNeighborhood(KESTEL);
        graph.addNeighborhood(MAHMUTLAR);
        graph.addNeighborhood(KONAKLI);
        graph.addNeighborhood(TURKLER);
        graph.addNeighborhood(AVSALLAR);

        // Yolları tablodaki sırayla ekle
        graph.addRoad(SARAY, KADIPASA);
        graph.addRoad(SARAY, OBA);
        graph.addRoad(SARAY, CIKCILLI);
        graph.addRoad(KADIPASA, KONAKLI);
        graph.addRoad(KONAKLI, TURKLER);
        graph.addRoad(TURKLER, AVSALLAR);
        graph.addRoad(OBA, CIKCILLI);
        graph.addRoad(OBA, TOSMUR);
        graph.addRoad(TOSMUR, KESTEL);
        graph.addRoad(KESTEL, MAHMUTLAR);
        graph.addRoad(CIKCILLI, KESTEL);

        return graph;
    }
}