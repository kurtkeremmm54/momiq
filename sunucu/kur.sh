#!/usr/bin/env bash
# Momiq'i Ubuntu 24.04 kurulu bir EC2 sunucusuna kurar.
# Kullanım: momiq-1.0.0.jar ile aynı klasörde  ->  sudo bash kur.sh
# Yeniden çalıştırmak güvenlidir: verileri silmez, uygulamayı ve site adresini günceller.
set -euo pipefail

if [ "$(id -u)" -ne 0 ]; then
    echo "Bu dosyayı 'sudo bash kur.sh' komutuyla çalıştırın."
    exit 1
fi

KLASOR="$(cd "$(dirname "$0")" && pwd)"
JAR="$KLASOR/momiq-1.0.0.jar"
if [ ! -f "$JAR" ]; then
    echo "momiq-1.0.0.jar bulunamadı. Dosyayı $KLASOR klasörüne yükleyin."
    exit 1
fi

echo "1/6 Programlar kuruluyor (Java 17, MySQL 8, Caddy)..."
export DEBIAN_FRONTEND=noninteractive
apt-get update -q
apt-get install -y -q openjdk-17-jre-headless mysql-server caddy curl openssl

echo "2/6 Yedek bellek hazırlanıyor..."
if [ ! -f /swapfile ]; then
    fallocate -l 1G /swapfile
    chmod 600 /swapfile
    mkswap /swapfile
    echo "/swapfile none swap sw 0 0" >> /etc/fstab
fi
swapon -a

echo "3/6 Şifreler ve veritabanı hazırlanıyor..."
# Şifreler yalnızca ilk kurulumda üretilir. Bu dosya silinirse eski notlar okunamaz.
if [ ! -f /etc/momiq.env ]; then
    (
        umask 077
        cat > /etc/momiq.env <<AYAR
MOMIQ_VT_ADRES=jdbc:mysql://localhost:3306/momiq
MOMIQ_VT_KULLANICI=momiq
MOMIQ_VT_SIFRE=$(openssl rand -hex 24)
MOMIQ_SIFRELEME_ANAHTARI=$(openssl rand -hex 32)
MOMIQ_GUVENLI_CEREZ=true
SERVER_ADDRESS=127.0.0.1
AYAR
    )
fi
VT_SIFRE="$(grep '^MOMIQ_VT_SIFRE=' /etc/momiq.env | cut -d= -f2)"
mysql <<SQL
CREATE DATABASE IF NOT EXISTS momiq;
CREATE USER IF NOT EXISTS 'momiq'@'localhost' IDENTIFIED BY '$VT_SIFRE';
ALTER USER 'momiq'@'localhost' IDENTIFIED BY '$VT_SIFRE';
GRANT ALL PRIVILEGES ON momiq.* TO 'momiq'@'localhost';
SQL

echo "4/6 Momiq hizmeti kuruluyor..."
id momiq >/dev/null 2>&1 || useradd --system --no-create-home --shell /usr/sbin/nologin momiq
install -D -m 644 "$JAR" /opt/momiq/momiq.jar
cat > /etc/systemd/system/momiq.service <<'HIZMET'
[Unit]
Description=Momiq
After=network-online.target mysql.service
Wants=network-online.target

[Service]
User=momiq
EnvironmentFile=/etc/momiq.env
ExecStart=/usr/bin/java -Xmx512m -jar /opt/momiq/momiq.jar
Restart=on-failure
RestartSec=10
NoNewPrivileges=true
PrivateTmp=true
ProtectSystem=full
ProtectHome=true

[Install]
WantedBy=multi-user.target
HIZMET
systemctl daemon-reload
systemctl enable -q momiq
systemctl restart momiq

echo "5/6 HTTPS adresi ayarlanıyor..."
# Sunucunun herkese açık IP'si AWS'nin bilgi hizmetinden okunur.
# sslip.io, 1-2-3-4.sslip.io adresini 1.2.3.4'e yönlendiren ücretsiz bir hizmettir; alan adı almak gerekmez.
JETON="$(curl -sf -m 5 -X PUT http://169.254.169.254/latest/api/token -H 'X-aws-ec2-metadata-token-ttl-seconds: 60')"
IP="$(curl -sf -m 5 -H "X-aws-ec2-metadata-token: $JETON" http://169.254.169.254/latest/meta-data/public-ipv4)"
ADRES="${IP//./-}.sslip.io"
cat > /etc/caddy/Caddyfile <<CADDY
$ADRES {
    encode gzip
    reverse_proxy 127.0.0.1:8080
}
CADDY
systemctl enable -q caddy
systemctl restart caddy

echo "6/6 Uygulamanın açılması bekleniyor..."
for _ in $(seq 60); do
    if curl -sf -m 3 -o /dev/null http://127.0.0.1:8080/; then
        echo
        echo "TAMAM. Momiq çalışıyor: https://$ADRES"
        echo "İlk açılışta HTTPS sertifikasının alınması bir dakika sürebilir."
        exit 0
    fi
    sleep 2
done
echo "Momiq açılamadı. Son kayıtlar:"
journalctl -u momiq -n 30 --no-pager
exit 1
