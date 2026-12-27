#!/usr/bin/env bash
# Siteyi GitHub'daki son kodla günceller. EC2 sunucusunda çalışır.
# İlk kez : git clone https://github.com/kurtkeremmm54/momiq.git && bash momiq/sunucu/guncelle.sh
# Sonra   : bash momiq/sunucu/guncelle.sh
# Kayıtlara ve şifrelere dokunmaz. Yeni sürüm açılmazsa eski sürüme döner.
set -euo pipefail

guncelle() {
    cd "$(dirname "${BASH_SOURCE[0]}")/.."

    echo "[1] Derleme programları kontrol ediliyor..."
    if ! command -v javac >/dev/null || ! command -v unzip >/dev/null; then
        sudo apt-get update -q
        sudo apt-get install -y -q openjdk-17-jdk-headless unzip
    fi

    echo "[2] Son kod GitHub'dan alınıyor..."
    git pull --ff-only

    echo "[3] Proje derleniyor, birkaç dakika sürebilir..."
    # Testler sunucuda değil, kod gönderilmeden önce bilgisayarda çalıştırılır.
    MAVEN_OPTS="-Xmx512m" ./mvnw -q -DskipTests clean package
    cp target/momiq-1.0.0.jar sunucu/

    echo "[4] Yeni sürüm kuruluyor..."
    if [ -f /opt/momiq/momiq.jar ]; then
        sudo cp /opt/momiq/momiq.jar /opt/momiq/onceki.jar
    fi
    if ! sudo bash sunucu/kur.sh; then
        if [ -f /opt/momiq/onceki.jar ]; then
            sudo cp /opt/momiq/onceki.jar /opt/momiq/momiq.jar
            sudo systemctl restart momiq
            echo "Yeni sürüm açılmadı. Önceki sürüme dönüldü."
        fi
        exit 1
    fi
    echo "Yayındaki sürüm: $(git log -1 --format='%h %s')"
}

# Aynı satırda olmaları önemli: 'git pull' bu dosyayı değiştirse bile çalışan kopya etkilenmez.
guncelle; exit
