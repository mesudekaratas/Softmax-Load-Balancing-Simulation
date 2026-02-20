# Softmax-Load-Balancing-Simulation

# Agentic Load Balancing Simulation 🚀

Bu proje, Dağıtık Sistemler dersi kapsamında, zamanla değişen (non-stationary) ve gürültülü (noisy) performans gösteren sunucular (server) arasında gecikmeyi (latency) minimize etmek amacıyla geliştirilmiş bir **istemci-taraflı yük dengeleyici (client-side load balancer)** simülasyonudur.

Proje, geleneksel yöntemler yerine **"Agentic Kodlama"** (Büyük Dil Modelleri ile orkestrasyon) prensipleri benimsenerek modüler bir mimaride sıfırdan inşa edilmiştir.

---

## Kullanılan Algoritma ve Çözülen Problemler

Sistemde klasik ve "kör" olan Round-Robin veya Random algoritmaları yerine, geçmiş verilere dayanarak olasılıksal kararlar alan **Softmax Action Selection (Çok Kollu Canavar / Multi-Armed Bandit)** algoritması kullanılmıştır.

Proje geliştirilirken iki büyük teknik zorluk aşılmıştır:

### 1. Nümerik Stabilite (Numerical Stability) Çözümü
Softmax formülünde yer alan $e^Q$ hesaplamaları sırasında, $Q$ (Ödül) değerlerinin büyümesi durumunda Java'da yaşanacak olan **Overflow (Hafıza Taşması)** problemini önlemek için matematiksel bir optimizasyon yapılmıştır. En büyük Q değeri ($Q_{max}$) bulunarak tüm değerlerden çıkarılmış, $e^{(Q - Q_{max})/\tau}$ formülü ile sistemin kusursuz bir stabilitede, çökmeden çalışması sağlanmıştır.

### 2. Zamanla Değişen (Non-stationary) Ortama Adaptasyon
Sunucuların ağ yükü gibi sebeplerle zamanla değişen performanslarına (drift) ayak uydurabilmek için standart ortalama alma yöntemi yerine **Sabit Adım Boyu (Constant Step-Size, $\alpha$)** kullanılmıştır. Böylece algoritma eski verileri üstel olarak unutarak güncel sunucu hızlarına çok daha hızlı adapte olabilmektedir.

---

## Teknolojiler ve Performans Analizi

* **Programlama Dili:** Java (Nesne Yönelimli Programlama - OOP)
* **Geliştirme Yaklaşımı:** Agentic Coding (LLM Destekli Modüler Tasarım)
* **Zaman Karmaşıklığı (Time Complexity):** $O(K)$ 
    * *(Burada K = Sunucu Sayısıdır. Nümerik stabilite hesaplamaları ve Softmax seçim süreci her bir istek için $O(K)$ sürede tamamlanarak yüksek performans sunar.)*

---

## Proje Dosya Yapısı

* `Server.java`: Kapsülleme (encapsulation) kullanılarak gürültülü (Gaussian noise) ve zamanla kayan (random walk) gecikme süreleri üreten sanal sunucu sınıfı.
* `SoftmaxLoadBalancer.java`: Sistemin beyni olan, nümerik stabiliteye sahip karar algoritmasını ve Q-değeri güncellemelerini barındıran yük dengeleyici sınıfı.
* `Simulation.java`: K adet sunucuyu başlatan, 10.000 adet istek (request) atarak sistemin çalışma zamanı ve gecikme istatistiklerini konsola yazdıran ana simülasyon sınıfı.

---

## 💻 Nasıl Çalıştırılır?

1. Projeyi bilgisayarınıza klonlayın:
   ```bash
   git clone [https://github.com/KULLANICI_ADIN/Agentic-Load-Balancer.git](https://github.com/KULLANICI_ADIN/Agentic-Load-Balancer.git)
