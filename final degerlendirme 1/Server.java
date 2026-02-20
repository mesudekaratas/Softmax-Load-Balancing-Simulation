import java.util.Random;

public class Server {
    private int id;
    private double currentTrueMeanLatency; // Sunucunun o anki "gerçek" ortalama gecikmesi
    private Random random;

    public Server(int id, double initialMeanLatency) {
        this.id = id;
        this.currentTrueMeanLatency = initialMeanLatency;
        this.random = new Random();
    }

    /**
     * Sunucuya gelen bir isteği (request) simüle eder ve milisaniye cinsinden gecikme döner.
     */
    public double getLatency() {
        // 1. GÜRÜLTÜ (Noisy) EKLENTİSİ: 
        // Sunucu her zaman tam ortalama hızında yanıt vermez. Anlık ağ yoğunluğu gibi sebeplerle
        // ortalamanın etrafında sapmalar olur. Burada standart sapması 10ms olan bir Gauss gürültüsü ekliyoruz.
        double noise = random.nextGaussian() * 10.0;
        double experiencedLatency = currentTrueMeanLatency + noise;

        // 2. ZAMANLA DEĞİŞEN (Non-stationary) EKLENTİSİ:
        // Sunucunun performansı sabit kalmaz. Zamanla ısınabilir, yorulabilir veya ağ yükü artabilir.
        // Her istekten sonra sunucunun "gerçek ortalamasını" rastgele bir yürüyüşle (Random Walk) azıcık kaydırıyoruz.
        // Örneğin: -2.0 ms ile +2.0 ms arasında bir kayma.
        double drift = (random.nextDouble() - 0.5) * 4.0;
        currentTrueMeanLatency += drift;

        // Gecikme süresi mantıken 1 milisaniyenin altına (veya negatife) düşemez.
        if (experiencedLatency < 1.0) {
            experiencedLatency = 1.0;
        }

        return experiencedLatency;
    }

    public int getId() {
        return id;
    }
    
    public double getCurrentTrueMeanLatency() {
        return currentTrueMeanLatency; // Sadece analiz ve grafik için, load balancer bunu GÖREMEZ!
    }
}