import java.util.ArrayList;
import java.util.List;

public class Simulation {

    public static void main(String[] args) {
        int K = 5; // Sunucu (Server) sayısı
        int totalRequests = 10000; // Toplam atılacak istek sayısı
        
        // Softmax Parametreleri
        // tau (sıcaklık): Yüksek olursa rastgelelik artar, düşük olursa sadece en iyiye odaklanır.
        double tau = 1.0; 
        // alpha (adım boyu): Eski verileri ne kadar hızlı unutacağımızı belirler (Non-stationary ortam için)
        double alpha = 0.1; 

        // 1. Sunucuları Başlat
        List<Server> servers = new ArrayList<>();
        // Sunuculara başlangıçta farklı ortalama gecikme süreleri (örneğin 50ms, 100ms vb.) atıyoruz.
        servers.add(new Server(0, 50.0));
        servers.add(new Server(1, 120.0));
        servers.add(new Server(2, 80.0));
        servers.add(new Server(3, 200.0));
        servers.add(new Server(4, 60.0));

        // 2. Yük Dengeleyiciyi (Load Balancer) Başlat
        SoftmaxLoadBalancer loadBalancer = new SoftmaxLoadBalancer(K, tau, alpha);

        // İstatistikleri tutmak için dizi (Hangi sunucu kaç kez seçildi?)
        int[] selectionCounts = new int[K];
        double totalLatency = 0.0;

        System.out.println("--- Dağıtık Sistem Yük Dengeleme Simülasyonu Başlıyor ---");
        System.out.println("Algoritma: Softmax Action Selection (Agentic AI Yardımıyla Kodlandı)\n");

        // 3. Simülasyon Döngüsü
        long startTime = System.currentTimeMillis(); // Çalışma zamanı analizi için kronometreyi başlat

        for (int i = 1; i <= totalRequests; i++) {
            // Adım 1: Yük dengeleyici geçmiş verilere bakarak bir sunucu seçer
            int selectedServerIndex = loadBalancer.selectServer();
            Server targetServer = servers.get(selectedServerIndex);

            // Adım 2: Seçilen sunucuya istek atılır ve gerçek (gürültülü) gecikme süresi tecrübe edilir
            double experiencedLatency = targetServer.getLatency();

            // Adım 3: Yük dengeleyici, tecrübe edilen gecikme ile Q değerlerini günceller
            loadBalancer.updateReward(selectedServerIndex, experiencedLatency);

            // İstatistikleri güncelle
            selectionCounts[selectedServerIndex]++;
            totalLatency += experiencedLatency;

            // Her 2000 istekte bir durumu konsola yazdır ki zamanla değişimi (non-stationary) görelim
            if (i % 2000 == 0) {
                System.out.println("İstek Sayısı: " + i);
                for (int j = 0; j < K; j++) {
                    System.out.printf("Sunucu %d | Seçilme Sayısı: %d | Güncel Gerçek Gecikme: %.2f ms\n",
                            j, selectionCounts[j], servers.get(j).getCurrentTrueMeanLatency());
                }
                System.out.println("--------------------------------------------------");
            }
        }

        long endTime = System.currentTimeMillis();
        
        // 4. Final Sonuçları
        System.out.println("\n=== SİMÜLASYON TAMAMLANDI ===");
        System.out.printf("Toplam İstek: %d\n", totalRequests);
        System.out.printf("Toplam Bekleme Süresi (Latency): %.2f ms\n", totalLatency);
        System.out.printf("Ortalama Gecikme: %.2f ms\n", (totalLatency / totalRequests));
        System.out.printf("Program Çalışma Süresi (Runtime): %d milisaniye\n", (endTime - startTime));
    }
}