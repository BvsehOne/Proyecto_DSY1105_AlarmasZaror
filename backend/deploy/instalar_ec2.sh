#!/bin/bash
# =====================================================================
#  Instalación del backend Alarmas Zaror en una EC2 Amazon Linux 2023
#  Uso (conectado por SSH a la EC2):
#     curl -O https://raw.githubusercontent.com/<usuario>/<repo>/<rama>/backend/deploy/instalar_ec2.sh
#     bash instalar_ec2.sh https://github.com/<usuario>/<repo>.git <rama>
# =====================================================================
set -euo pipefail

REPO_URL="${1:-https://github.com/BvsehOne/Proyecto_DSY1105_AlarmasZaror.git}"
RAMA="${2:-main}"
APP_DIR=/home/ec2-user/app

echo ">> 1/6 Instalando Java 17 (Amazon Corretto), Git y cliente MySQL"
sudo dnf install -y java-17-amazon-corretto-headless git mariadb105

echo ">> 2/6 Creando 2 GB de memoria swap (la t2/t3.micro tiene solo 1 GB de RAM)"
if [ ! -f /swapfile ]; then
  sudo dd if=/dev/zero of=/swapfile bs=1M count=2048
  sudo chmod 600 /swapfile
  sudo mkswap /swapfile
  sudo swapon /swapfile
  echo '/swapfile swap swap defaults 0 0' | sudo tee -a /etc/fstab
fi

echo ">> 3/6 Descargando el código ($RAMA)"
rm -rf ~/codigo
git clone --depth 1 --branch "$RAMA" "$REPO_URL" ~/codigo

echo ">> 4/6 Compilando el JAR (tarda 3-6 minutos la primera vez)"
cd ~/codigo/backend
chmod +x gradlew
./gradlew bootJar --no-daemon -x test

echo ">> 5/6 Copiando la aplicación a $APP_DIR"
mkdir -p "$APP_DIR"
cp build/libs/alarmas-zaror.jar "$APP_DIR/"
if [ ! -f "$APP_DIR/zaror.env" ]; then
  cp deploy/zaror.env.ejemplo "$APP_DIR/zaror.env"
  echo "   !! Edita $APP_DIR/zaror.env con el endpoint, usuario y clave de RDS"
fi

echo ">> 6/6 Registrando el servicio systemd"
sudo cp deploy/alarmas-zaror.service /etc/systemd/system/alarmas-zaror.service
sudo systemctl daemon-reload
sudo systemctl enable alarmas-zaror
sudo systemctl restart alarmas-zaror

IP=$(curl -s --max-time 3 http://checkip.amazonaws.com || echo "IP_PUBLICA")
echo ""
echo "Listo. En ~30 segundos abre:  http://$IP:8080   (panel del profesor)"
echo "Ver logs:   sudo journalctl -u alarmas-zaror -f"
