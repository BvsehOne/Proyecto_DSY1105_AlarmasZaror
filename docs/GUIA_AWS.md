# Guía paso a paso: desplegar Alarmas Zaror en AWS

**Resultado final**

```
 App Android ──HTTP──▶ EC2 (Spring Boot :8080) ──JDBC──▶ RDS MySQL (:3306)
                         │                                  ▲
 Profesor (navegador) ───┘  http://IP:8080  panel en vivo   │
 Profesor (MySQL Workbench) ────────────────────────────────┘  usuario "profesor" (solo lectura)
```

Ambos puntos de conexión (EC2 puerto 8080 y RDS puerto 3306) quedan abiertos **desde cualquier IP (0.0.0.0/0)** para que el profesor pueda ver los datos en tiempo real desde donde esté. Es lo que pidieron, pero es inseguro para un sistema real: por eso el usuario del profesor es de **solo lectura** y al terminar el semestre deben borrar todo (paso 10).

> Escrito para **AWS Academy Learner Lab** (lo que usa Duoc) y también funciona en una cuenta normal. En Learner Lab: *Start Lab* → esperar el punto verde → *AWS*. La región es `us-east-1` (N. Virginia).

---

## Paso 0 — Subir el código a GitHub

```bash
git push origin feature/ep3-persistencia-aws-kover
```
Luego en GitHub creen un *Pull Request* hacia `develop` y después hacia `main` (sirve como evidencia de trabajo colaborativo, IE 2.3.2). El script de instalación descarga el código desde GitHub.

## Paso 1 — Grupos de seguridad (firewall)

**EC2 → Security Groups → Create security group**

1. `sg-zaror-backend` (VPC por defecto). Reglas de entrada:
   | Tipo | Puerto | Origen | Para qué |
   |---|---|---|---|
   | SSH | 22 | My IP | Conectarse ustedes |
   | Custom TCP | 8080 | Anywhere-IPv4 `0.0.0.0/0` | App + panel del profesor |
2. `sg-zaror-db`. Reglas de entrada:
   | Tipo | Puerto | Origen | Para qué |
   |---|---|---|---|
   | MYSQL/Aurora | 3306 | `sg-zaror-backend` | El backend |
   | MYSQL/Aurora | 3306 | Anywhere-IPv4 `0.0.0.0/0` | Profesor con Workbench |

## Paso 2 — Crear la base de datos (RDS MySQL)

**RDS → Create database**

1. *Standard create* → **MySQL** → versión 8.0.x.
2. Plantilla **Free tier** (o *Sandbox*).
3. DB instance identifier: `zaror-db` · Master username: `admin` · contraseña propia (anótenla).
4. Clase: `db.t3.micro` (o `db.t4g.micro`) · Almacenamiento 20 GB gp2, **desmarcar** autoscaling.
5. Connectivity: **Public access = Yes** · VPC security group: `sg-zaror-db` (quitar `default`).
6. *Additional configuration* → **Initial database name: `zaror`** · desmarcar backups automáticos (ahorra créditos).
7. *Create database*. Tarda 5–10 min. Cuando diga **Available**, copien el **Endpoint** (ej. `zaror-db.xxxx.us-east-1.rds.amazonaws.com`).

## Paso 3 — Crear el servidor (EC2)

**EC2 → Launch instance**

1. Nombre `zaror-backend` · AMI **Amazon Linux 2023** · tipo `t2.micro` o `t3.micro` (t3.small si hay créditos: compila más rápido).
2. Key pair: en Learner Lab usen **vockey** (se descarga desde *AWS Details → Download PEM*). En cuenta normal, *Create new key pair* `.pem`.
3. Network settings → *Select existing security group* → `sg-zaror-backend` · *Auto-assign public IP: Enable*.
4. Storage 8 GB → *Launch instance*.

## Paso 4 — Instalar el backend

Conéctense: **EC2 → la instancia → Connect → EC2 Instance Connect → Connect** (no necesita .pem). O desde Windows PowerShell:
```powershell
ssh -i labsuser.pem ec2-user@IP_PUBLICA
```
En la terminal de la EC2:
```bash
curl -O https://raw.githubusercontent.com/BvsehOne/Proyecto_DSY1105_AlarmasZaror/main/backend/deploy/instalar_ec2.sh
bash instalar_ec2.sh https://github.com/BvsehOne/Proyecto_DSY1105_AlarmasZaror.git main
```
(Si el repo es privado, háganlo público durante la evaluación o usen un token en la URL.)

Ahora configuren la conexión a RDS:
```bash
nano ~/app/zaror.env
```
Reemplacen `ENDPOINT_RDS_AQUI` y `TU_CLAVE_RDS`, guarden (Ctrl+O, Enter, Ctrl+X) y reinicien:
```bash
sudo systemctl restart alarmas-zaror
sudo journalctl -u alarmas-zaror -f      # esperar "Started AlarmasApplicationKt"; salir con Ctrl+C
```

## Paso 5 — IP fija (recomendado)

En Learner Lab la IP pública cambia cada vez que se apaga el lab. **EC2 → Elastic IPs → Allocate → Actions → Associate** → elegir `zaror-backend`. Esa IP ya no cambia.

## Paso 6 — Verificar

En el navegador:
- `http://IP:8080/api/estado` → `{"estado":"OK","baseDatos":"MySQL",...}` ← confirma que está conectado a RDS (si dice `H2`, el `zaror.env` está mal).
- `http://IP:8080` → **panel del profesor** (se actualiza cada 3 s).
- Prueba del endpoint "cualquier dato" desde la EC2 o tu PC:
  ```bash
  curl -X POST http://IP:8080/api/eventos -H "Content-Type: application/json" -d '{"tipo":"PRUEBA","dispositivo":"curl","datos":{"hola":"profe","numero":7}}'
  ```
  Debe aparecer al instante en la bitácora del panel.

## Paso 7 — Crear el usuario de solo lectura para el profesor

En la EC2 (ya tiene el cliente MySQL instalado):
```bash
mysql -h ENDPOINT_RDS -u admin -p < ~/codigo/backend/deploy/base_datos.sql
```
Datos para el profesor (MySQL Workbench → *+* nueva conexión):
| Campo | Valor |
|---|---|
| Hostname | endpoint de RDS |
| Port | 3306 |
| Username | `profesor` |
| Password | la que pusieron en `base_datos.sql` |
| Default schema | `zaror` |

Consultas para la defensa: `SELECT * FROM alertas ORDER BY id DESC;` y `SELECT * FROM eventos ORDER BY id DESC LIMIT 20;`

## Paso 8 — Apuntar la app a AWS

En `gradle.properties` (raíz del proyecto Android):
```properties
zaror.apiBaseUrl=http://IP_ELASTICA:8080/
```
Android Studio → *Sync Now* → Run ▶. Emitan una alerta con foto y GPS: en el panel aparece en ~3 s, con miniatura de la foto, y en la app la tarjeta cambia de "📱 Solo local" a "☁️ En AWS".

## Paso 9 — Actualizar después de un cambio

```bash
cd ~/codigo && git pull && cd backend && ./gradlew bootJar --no-daemon -x test \
  && cp build/libs/alarmas-zaror.jar ~/app/ && sudo systemctl restart alarmas-zaror
```

## Paso 10 — Al terminar (no gastar créditos)

Learner Lab: *End Lab* detiene la EC2 (RDS también se detiene). Al final del semestre: borrar EC2, liberar la Elastic IP (cobra si queda sin asociar), borrar RDS y los security groups.

---

## Problemas comunes

| Síntoma | Causa / solución |
|---|---|
| El navegador no abre `IP:8080` | Falta la regla 8080 `0.0.0.0/0` en `sg-zaror-backend`, o el servicio no partió: `sudo systemctl status alarmas-zaror`. |
| `/api/estado` dice `H2` | `zaror.env` no se leyó: revisar nombre y ruta `/home/ec2-user/app/zaror.env`, luego `restart`. |
| Log: `Communications link failure` | `sg-zaror-db` no permite al backend, o endpoint mal escrito. |
| Log: `Access denied for user 'admin'` | Clave de RDS incorrecta en `zaror.env`. |
| Compilación muere con `Killed` | Poca RAM: el script crea swap; si persiste usar `t3.small` o compilar en el PC y subir el JAR con `scp`. |
| La app no envía (tarjeta queda "📱 Solo local") | IP mal en `gradle.properties`, falta *Sync*, o el teléfono no tiene internet. Botón ⟳ reintenta. |
| Workbench del profesor no conecta | RDS sin *Public access = Yes* o falta regla 3306 `0.0.0.0/0`. |
