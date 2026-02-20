import java.util.Random;

public class SoftmaxLoadBalancer {
    private int numberOfServers;
    private double[] qValues; // Sunucuların tahmini ödül (kalite) değerleri
    private double tau;       // Sıcaklık (Temperature) parametresi
    private double alpha;     // Sabit adım boyu (Constant step-size) - Non-stationary için
    private Random random;

    public SoftmaxLoadBalancer(int numberOfServers, double tau, double alpha) {
        this.numberOfServers = numberOfServers;
        this.qValues = new double[numberOfServers];
        this.tau = tau;
        this.alpha = alpha;
        this.random = new Random();
        
        // Başlangıçta tüm sunucular hakkında bilgisiziz (Q değerleri 0)
        for (int i = 0; i < numberOfServers; i++) {
            this.qValues[i] = 0.0; 
        }
    }

    /**
     * Softmax algoritmasına göre bir sunucu seçer.
     * @return Seçilen sunucunun ID'si (indeksi)
     */
    public int selectServer() {
        // 1. NÜMERİK STABİLİTE (Numerical Stability) ÇÖZÜMÜ:
        // Math.exp() fonksiyonu çok büyük değerlerde "Overflow" (hafıza taşması) yapar ve NaN (Not a Number) döner.
        // Bunu engellemek için Q değerlerinin en büyüğünü (maxQ) bulup, formüldeki tüm Q'lardan çıkarıyoruz.
        double maxQ = qValues[0];
        for (int i = 1; i < numberOfServers; i++) {
            if (qValues[i] > maxQ) {
                maxQ = qValues[i];
            }
        }

        // 2. Softmax olasılıklarını hesapla
        double[] probabilities = new double[numberOfServers];
        double sumExp = 0.0;

        for (int i = 0; i < numberOfServers; i++) {
            // Formül: e^((Q - maxQ) / tau)
            double expVal = Math.exp((qValues[i] - maxQ) / tau);
            probabilities[i] = expVal;
            sumExp += expVal;
        }

        // 3. Olasılıkları normalize et (toplamları 1.0 olacak şekilde ayarla)
        for (int i = 0; i < numberOfServers; i++) {
            probabilities[i] /= sumExp;
        }

        // 4. Rulet Tekerleği (Roulette Wheel) yöntemiyle rastgele seçim yap
        double randVal = random.nextDouble();
        double cumulativeProb = 0.0;

        for (int i = 0; i < numberOfServers; i++) {
            cumulativeProb += probabilities[i];
            if (randVal <= cumulativeProb) {
                return i; // Seçilen sunucunun indeksini dön
            }
        }
        
        return numberOfServers - 1; // Yuvarlama hatalarına karşı fallback
    }

    /**
     * İsteğin sonucuna göre sunucunun Q (kalite) değerini günceller.
     */
    public void updateReward(int serverIndex, double latency) {
        // Amacımız gecikmeyi minimize etmek, yani ödülü maksimize etmek.
        // Bu yüzden gecikmeyi negatif bir değere çevirerek "Ödül" (Reward) olarak kabul ediyoruz.
        double reward = -latency;

        // ZAMANLA DEĞİŞEN (Non-stationary) ORTAM ÇÖZÜMÜ:
        // Standart Multi-Armed Bandit'te Q değeri güncellenirken (1/n) kullanılır. 
        // Ancak bizim sunucularımızın performansı zamanla değişiyor. Eski verileri "unutmamız" ve 
        // güncel verilere daha çok ağırlık vermemiz lazım. Bu yüzden sabit bir 'alpha' kullanıyoruz.
        qValues[serverIndex] = qValues[serverIndex] + alpha * (reward - qValues[serverIndex]);
    }
}
