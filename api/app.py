from flask import Flask, request, jsonify
from flask_cors import CORS
import psycopg2
import subprocess
import tempfile
import os
import logging
import re
from urllib.parse import unquote
from datetime import datetime
import base64
from cryptography.hazmat.primitives import hashes, serialization
from cryptography.hazmat.primitives.asymmetric import padding
from cryptography.x509 import load_pem_x509_certificate

app = Flask(__name__)
CORS(app)
# Dossier où seront stockés les certificats
CERT_DIR = "./pfx_certs"
os.makedirs(CERT_DIR, exist_ok=True)

# Fonction utilitaire pour obtenir le chemin absolu dans CERT_DIR
def cert_path(filename):
    return os.path.abspath(os.path.join(CERT_DIR, filename))

CA_CERT = cert_path("ca.crt")
CA_KEY = cert_path("ca.key")

# Chemin du fichier openssl.cnf sur ta machine (à adapter)
OPENSSL_CNF = r"C:\Users\USER\anaconda3\Library\ssl\openssl.cnf"

def generate_ca():
    if not os.path.exists(CA_KEY) or not os.path.exists(CA_CERT):
        print("Génération de la CA...")
        subprocess.run(["openssl", "genrsa", "-out", CA_KEY, "2048"], check=True)
        subprocess.run([
            "openssl", "req", "-x509", "-new", "-nodes", "-key", CA_KEY,
            "-sha256", "-days", "1024", "-out", CA_CERT,
            "-subj", "/C=TN/ST=Tunis/L=Tunis/O=ONPF/OU=Informatique/CN=CA/emailAddress=ca@onpf.tn",
            "-config", OPENSSL_CNF
        ], check=True)

@app.route("/api/pfx/generate", methods=["POST"])
def generate_pfx():
    data = request.get_json()
    print("Data reçue:", data)  # DEBUG

    username = data.get("username") if data else None
    password = data.get("password") if data else None

    if not username or not password:
        return jsonify({"status": "ERROR", "message": "username and password required"}), 400

    key_path = cert_path("key.pem")
    csr_path = cert_path(f"{username}.csr")
    cert_path_ = cert_path("cert.pem")
    pfx_path = cert_path(f"{username}.pfx")

    if os.path.exists(pfx_path):
        return jsonify({"status": "ALREADY_EXISTS", "message": "Le fichier PFX existe déjà"}), 400

    try:
        # Appel de ta fonction pour générer la CA si nécessaire
        generate_ca()

        # Génération clé privée
        subprocess.run(["openssl", "genrsa", "-out", key_path, "2048"], check=True)

        # Génération CSR
        subj = f"/C=TN/ST=Tunis/L=Tunis/O=ONPF/OU=Informatique/CN={username}/emailAddress={username}@onpf.tn"
        subprocess.run([
            "openssl", "req", "-new", "-key", key_path, "-out", csr_path,
            "-subj", subj,
            "-config", OPENSSL_CNF
        ], check=True)

        # Signature certificat
        subprocess.run([
            "openssl", "x509", "-req",
            "-in", csr_path,
            "-CA", CA_CERT,
            "-CAkey", CA_KEY,
            "-CAcreateserial",
            "-out", cert_path_,
            "-days", "365",
            "-sha256",
            "-extfile", OPENSSL_CNF,
            "-extensions", "v3_req"
        ], check=True)

        # Création fichier PFX
        subprocess.run([
            "openssl", "pkcs12", "-export",
            "-out", pfx_path,
            "-inkey", key_path,
            "-in", cert_path_,
            "-passout", f"pass:{password}"
        ], check=True)

        # Extraction clé privée et certificat du PFX (vérification)
        subprocess.run([
            "openssl", "pkcs12", "-in", pfx_path,
            "-nocerts", "-out", key_path,
            "-nodes", "-passin", f"pass:{password}"
        ], check=True)

        subprocess.run([
            "openssl", "pkcs12", "-in", pfx_path,
            "-clcerts", "-nokeys", "-out", cert_path_,
            "-passin", f"pass:{password}"
        ], check=True)

        return jsonify({"status": "SUCCESS", "message": f"key.pem et cert.pem générés pour {username}"}), 200

    except subprocess.CalledProcessError as e:
        return jsonify({"status": "ERROR", "message": f"Erreur OpenSSL : {e}"}), 500
    except Exception as e:
        return jsonify({"status": "ERROR", "message": str(e)}), 500@app.route("/api/pfx/generate", methods=["POST"])
def generate_pfx():
    data = request.get_json()
    print("Data reçue:", data)  # DEBUG

    username = data.get("username") if data else None
    password = data.get("password") if data else None

    if not username or not password:
        return jsonify({"status": "ERROR", "message": "username and password required"}), 400

    key_path = cert_path("key.pem")
    csr_path = cert_path(f"{username}.csr")
    cert_path_ = cert_path("cert.pem")
    pfx_path = cert_path(f"{username}.pfx")

    if os.path.exists(pfx_path):
        return jsonify({"status": "ALREADY_EXISTS", "message": "Le fichier PFX existe déjà"}), 400

    try:
        # Appel de ta fonction pour générer la CA si nécessaire
        generate_ca()

        # Génération clé privée
        subprocess.run(["openssl", "genrsa", "-out", key_path, "2048"], check=True)

        # Génération CSR
        subj = f"/C=TN/ST=Tunis/L=Tunis/O=ONPF/OU=Informatique/CN={username}/emailAddress={username}@onpf.tn"
        subprocess.run([
            "openssl", "req", "-new", "-key", key_path, "-out", csr_path,
            "-subj", subj,
            "-config", OPENSSL_CNF
        ], check=True)

        # Signature certificat
        subprocess.run([
            "openssl", "x509", "-req",
            "-in", csr_path,
            "-CA", CA_CERT,
            "-CAkey", CA_KEY,
            "-CAcreateserial",
            "-out", cert_path_,
            "-days", "365",
            "-sha256",
            "-extfile", OPENSSL_CNF,
            "-extensions", "v3_req"
        ], check=True)

        # Création fichier PFX
        subprocess.run([
            "openssl", "pkcs12", "-export",
            "-out", pfx_path,
            "-inkey", key_path,
            "-in", cert_path_,
            "-passout", f"pass:{password}"
        ], check=True)

        # Extraction clé privée et certificat du PFX (vérification)
        subprocess.run([
            "openssl", "pkcs12", "-in", pfx_path,
            "-nocerts", "-out", key_path,
            "-nodes", "-passin", f"pass:{password}"
        ], check=True)

        subprocess.run([
            "openssl", "pkcs12", "-in", pfx_path,
            "-clcerts", "-nokeys", "-out", cert_path_,
            "-passin", f"pass:{password}"
        ], check=True)

        return jsonify({"status": "SUCCESS", "message": f"key.pem et cert.pem générés pour {username}"}), 200

    except subprocess.CalledProcessError as e:
        return jsonify({"status": "ERROR", "message": f"Erreur OpenSSL : {e}"}), 500
    except Exception as e:
        return jsonify({"status": "ERROR", "message": str(e)}), 500

@app.route("/api/pfx/list", methods=["GET"])
def list_pfx():
    username = request.args.get("username")

    if not username:
        return jsonify({"error": "Username is required"}), 400

    cert_path = os.path.join(CERT_DIR, f"{username}.pfx")

    if os.path.exists(cert_path):
        return jsonify([f"{username}.pfx"])
    return jsonify([])


# Configuration de la base de données PostgreSQL
DB_CONFIG = {
    "dbname": "pfe",
    "user": "postgres",
    "password": "nourhene",
    "host": "localhost",
    "port": "5432",
}

# Connexion à la base de données
def get_db_connection():
    try:
        return psycopg2.connect(**DB_CONFIG)
    except psycopg2.Error as e:
        logging.error(f"Erreur de connexion à la base de données : {e}")
        return None

# Configurer les logs
logging.basicConfig(level=logging.DEBUG)

# ===================== ROUTES CERTIFICATS =====================

@app.route("/generate-csr", methods=["POST"])
def generate_csr():
    data = request.json
    email = data.get("email")
    status = data.get("status", "en attente")

    if not email:
        return jsonify({"error": "Email requis"}), 400

    if status not in ["validé", "en attente", "pas encore validé"]:
        return jsonify({"error": "Statut invalide."}), 400

    conn = get_db_connection()
    if conn is None:
        return jsonify({"error": "Erreur de connexion à la base de données"}), 500

    try:
        with conn.cursor() as cursor:
            cursor.execute("SELECT username FROM users WHERE email = %s", (email,))
            user_data = cursor.fetchone()
            if user_data is None:
                return jsonify({"error": "Utilisateur non trouvé"}), 404

            username = user_data[0]
            subject = f"/C=TN/ST=Tunis/L=Tunis/O=ONPF/OU=Informatique/CN={username}/emailAddress={email}"

            temp_dir = tempfile.gettempdir()
            key_file = os.path.join(temp_dir, f"{username}.key")
            csr_file = os.path.join(temp_dir, f"{username}.csr")

            openssl_cmd = [
                r"C:\Users\USER\anaconda3\Library\bin\openssl.exe",
                "req", "-new", "-newkey", "rsa:2048", "-nodes",
                "-keyout", key_file, "-out", csr_file,
                "-subj", subject,
                "-config", r"C:\Users\USER\Desktop\openssl\openssl.cnf"
            ]

            subprocess.run(openssl_cmd, check=True)

            with open(csr_file, "r") as f:
                csr_pem = f.read()

            with open(key_file, "r") as f:
                private_key = f.read()

            cursor.execute("""
                INSERT INTO certification_requests (username, email, csr, private_key, status)
                VALUES (%s, %s, %s, %s, %s)
                ON CONFLICT (email) DO UPDATE
                SET username = EXCLUDED.username,
                    csr = EXCLUDED.csr,
                    private_key = EXCLUDED.private_key,
                    status = EXCLUDED.status;
            """, (username, email, csr_pem, private_key, status))

            conn.commit()
            return jsonify({"message": "CSR généré et enregistré avec succès", "csr": csr_pem})

    except subprocess.CalledProcessError as e:
        return jsonify({"error": f"Erreur OpenSSL : {e}"}), 500

    except psycopg2.Error as e:
        return jsonify({"error": f"Erreur PostgreSQL : {e}"}), 500

    finally:
        conn.close()

@app.route('/get-csr-data', methods=['GET'])
def get_csr_data():
    email = request.args.get('email')
    decoded_email = unquote(email)

    EMAIL_REGEX = r'^[\w\.-]+@[\w\.-]+\.\w+$'
    if not re.match(EMAIL_REGEX, decoded_email):
        return jsonify({'error': 'Format d\'email invalide'}), 400

    conn = get_db_connection()
    if conn is None:
        return jsonify({"error": "Erreur de connexion à la base de données"}), 500

    try:
        with conn.cursor() as cursor:
            cursor.execute("SELECT username FROM certification_requests WHERE email = %s", (decoded_email,))
            result = cursor.fetchone()

            if result:
                username = result[0]
                subject = {
                    "CN": username,
                    "EmailAddress": decoded_email,
                    "C": "TN",
                    "ST": "Tunis",
                    "O": "ONPF",
                    "OU": "Informatique"
                }
                return jsonify(subject)
            else:
                return jsonify({"error": "Utilisateur non trouvé"}), 404

    except psycopg2.Error as e:
        return jsonify({"error": f"Erreur PostgreSQL : {e}"}), 500

    finally:
        conn.close()

@app.route('/list-certificates', methods=['GET'])
def list_certificates():
    state = request.args.get('state', 'valid')

    conn = get_db_connection()
    if conn is None:
        return jsonify({"error": "Erreur de connexion à la base de données"}), 500

    try:
        with conn.cursor() as cursor:
            cursor.execute("""
                SELECT username, email, status, created_at
                FROM certification_requests
                WHERE status = %s
                ORDER BY created_at DESC
            """, (state,))
            results = cursor.fetchall()

            certificats = [{
                "commonName": row[0],
                "emailAddress": row[1],
                "state": row[2],
                "createdAt": row[3].strftime('%Y-%m-%d %H:%M:%S') if row[3] else None
            } for row in results]

            return jsonify(certificats)

    except psycopg2.Error as e:
        return jsonify({"error": f"Erreur PostgreSQL : {e}"}), 500

    finally:
        conn.close()

@app.route('/update-csr-status', methods=['POST'])
def update_csr_status():
    data = request.json
    common_name = data.get("commonName")

    if not common_name:
        return jsonify({"error": "Le nom commun est requis"}), 400

    conn = get_db_connection()
    if conn is None:
        return jsonify({"error": "Erreur de connexion à la base de données"}), 500

    try:
        with conn.cursor() as cursor:
            cursor.execute("""
                UPDATE certification_requests
                SET status = 'validé'
                WHERE username = %s
            """, (common_name,))
            if cursor.rowcount == 0:
                return jsonify({"error": "Aucune CSR trouvée"}), 404
            conn.commit()
            return jsonify({"message": "Statut mis à jour"}), 200

    except psycopg2.Error as e:
        return jsonify({"error": f"Erreur PostgreSQL : {e}"}), 500

    finally:
        conn.close()

@app.route('/revoke-certificate', methods=['POST'])
def revoke_certificate():
    data = request.json
    common_name = data.get("commonName")

    if not common_name:
        return jsonify({"error": "Le nom commun est requis"}), 400

    conn = get_db_connection()
    if conn is None:
        return jsonify({"error": "Erreur de connexion à la base de données"}), 500

    try:
        with conn.cursor() as cursor:
            cursor.execute("""
                UPDATE certification_requests
                SET status = 'révoqué'
                WHERE username = %s
            """, (common_name,))
            if cursor.rowcount == 0:
                return jsonify({"error": "Aucune CSR trouvée"}), 404
            conn.commit()
            return jsonify({"message": "Certificat révoqué"}), 200

    except psycopg2.Error as e:
        return jsonify({"error": f"Erreur PostgreSQL : {e}"}), 500

    finally:
        conn.close()

# ===================== ROUTES SIF =====================

@app.route('/api/sif/ajouter', methods=['POST'])
def ajouter_compte():
    data = request.get_json()
    username = data.get('username')
    mot_de_passe = data.get('motDePasse')

    conn = get_db_connection()
    if conn is None:
        return jsonify({"message": "Erreur de connexion à la base de données"}), 500

    try:
        cur = conn.cursor()
        cur.execute("SELECT * FROM compte_sif WHERE username = %s", (username,))
        existing = cur.fetchone()

        if existing:
            return jsonify({"message": "Le compte existe déjà."}), 409

        cur.execute(
            "INSERT INTO compte_sif (username, mot_de_passe) VALUES (%s, %s)",
            (username, mot_de_passe)
        )
        conn.commit()
        return jsonify({"message": f"Compte ajouté avec succès : {username}"}), 200

    except Exception as e:
        return jsonify({"message": f"Erreur serveur : {str(e)}"}), 500

    finally:
        cur.close()
        conn.close()

# ===================== ROUTE MINUTES =====================
@app.route('/retrieve-minutes', methods=['POST'])
def retrieve_minutes():
    employee_id = request.json.get('employeeId')
    date_str = request.json.get('date')

    if not employee_id:
        return jsonify({"error": "L'identifiant de l'employé est requis."}), 400

    try:
        employee_id = int(employee_id)
    except ValueError:
        return jsonify({"error": "L'identifiant de l'employé doit être un entier."}), 400

    if not date_str:
        return jsonify({"error": "La date est requise."}), 400

    try:
        date = datetime.strptime(date_str, '%Y-%m-%d').date()
    except ValueError:
        return jsonify({"error": f"Le format de la date '{date_str}' est invalide. Utilisez 'YYYY-MM-DD'."}), 400

    try:
        conn = get_db_connection()
        cur = conn.cursor()

        cur.execute("""
            SELECT coddemins, numerodit, tytptitre, datinsc, statut, vrefus
            FROM minute
            WHERE employe_id = %s AND datinsc = %s
        """, (employee_id, date))

        minutes = cur.fetchall()

        cur.close()
        conn.close()

        if not minutes:
            return jsonify({"error": "Aucune minute trouvée pour cet employé à cette date."}), 404

        result = [{
            'coddemins': m[0],
            'numerodit': m[1],
            'tytptitre': m[2],
            'datinsc': m[3].strftime('%Y-%m-%d'),
            'statut': m[7],
            'vrefus': m[5]
        } for m in minutes]

        return jsonify(result)

    except Exception as e:
        return jsonify({"error": "Erreur de connexion à la base de données", "details": str(e)}), 500

@app.route('/sign-minute', methods=['POST'])
def sign_minute():
    print("Headers reçus :", request.headers)
    print("Données brutes reçues :", request.data)  # affiche le corps brut reçu

    try:
        data = request.get_json(force=True)
        print("JSON parsé :", data)

        numerodit = data.get('numerodit')
        username = data.get('username')  # nom de l'utilisateur (ex : nour)

        if not numerodit or not isinstance(numerodit, str) or not username:
            return jsonify({"error": "Le numéro du dit et le nom d'utilisateur sont requis"}), 400

        # Chemin vers la clé privée de l'utilisateur
        key_path = f"C:/Users/USER/Desktop/CSRs/{username}.key"

        if not os.path.exists(key_path):
            return jsonify({"error": f"Clé privée non trouvée pour l'utilisateur {username}"}), 404

        # Charger la clé privée
        with open(key_path, "rb") as key_file:
            private_key = serialization.load_pem_private_key(key_file.read(), password=None)

        conn = get_db_connection()
        if conn is None:
            return jsonify({"error": "Erreur de connexion à la base de données"}), 500

        with conn:
            with conn.cursor() as cursor:
                cursor.execute("SELECT * FROM minute WHERE numerodit = %s", (numerodit,))
                minute = cursor.fetchone()

                if not minute:
                    return jsonify({"error": "Minute non trouvée"}), 404

                contenu = minute[5]  # colonne 'vrefus' = texte à signer
                statut = minute[7]   # colonne 'statut'

                if statut == "signée":
                    return jsonify({"message": "La minute a déjà été signée."}), 200

                # Signature électronique
                contenu_bytes = contenu.encode('utf-8')
                signature = private_key.sign(
                    contenu_bytes,
                    padding.PKCS1v15(),
                    hashes.SHA256()
                )
                signature_b64 = base64.b64encode(signature).decode('utf-8')

                # Mettre à jour statut et signature dans la base
                cursor.execute(
                    "UPDATE minute SET statut = %s, signature = %s WHERE numerodit = %s",
                    ("signée", signature_b64, numerodit)
                )

                logging.info(f"Minute {numerodit} signée électroniquement par {username}.")
                return jsonify({
                    "message": f"Minute {numerodit} signée avec succès.",
                    "signature": signature_b64
                }), 200

    except Exception as e:
        logging.exception("Erreur inattendue lors de la signature.")
        return jsonify({"error": f"Erreur serveur : {str(e)}"}), 500

    finally:
        if 'conn' in locals() and conn:
            conn.close()
@app.route('/verify-minute-signature', methods=['POST'])
def verify_minute_signature():
    try:
        data = request.get_json(force=True)
        numerodit = data.get('numerodit')
        username = data.get('username')

        if not numerodit or not username:
            return jsonify({"error": "Le numéro du dit et le nom d'utilisateur sont requis"}), 400

        # Connexion à la base
        conn = get_db_connection()
        if conn is None:
            return jsonify({"error": "Erreur de connexion à la base de données"}), 500

        with conn:
            with conn.cursor() as cursor:
                # Récupérer contenu et signature
                cursor.execute("SELECT vrefus, signature FROM minute WHERE numerodit = %s", (numerodit,))
                row = cursor.fetchone()
                if not row:
                    return jsonify({"error": "Minute non trouvée"}), 404

                contenu = row[0]  # ici 'vrefus' correspond à ton champ texte du contenu de la minute
                signature_b64 = row[1]

                if not signature_b64:
                    return jsonify({"error": "Minute non signée"}), 400

                # Charger certificat utilisateur (.crt)
                crt_path = f"C:/Users/USER/Desktop/CSRs/{username}.crt"

                if not os.path.exists(crt_path):
                    return jsonify({"error": f"Certificat non trouvé pour {username}"}), 404

                with open(crt_path, "rb") as crt_file:
                    cert = load_pem_x509_certificate(crt_file.read())
                    public_key = cert.public_key()

                signature = base64.b64decode(signature_b64)
                contenu_bytes = contenu.encode('utf-8')

                # Vérification signature
                public_key.verify(
                    signature,
                    contenu_bytes,
                    padding.PKCS1v15(),
                    hashes.SHA256()
                )

                return jsonify({"message": "Signature valide"}), 200

    except Exception as e:
        logging.exception("Erreur lors de la vérification de la signature")
        return jsonify({"error": f"❌ Signature invalide ou erreur : {str(e)}"}), 400

    finally:
        if 'conn' in locals() and conn:
            conn.close()
@app.route('/get-minute/<numerodit>', methods=['GET'])
def get_minute(numerodit):
    try:
        conn = get_db_connection()
        if conn is None:
            return jsonify({"error": "Erreur de connexion à la base de données"}), 500

        with conn:
            with conn.cursor() as cursor:
                cursor.execute("SELECT * FROM minute WHERE numerodit = %s", (numerodit,))
                minute = cursor.fetchone()

                if not minute:
                    return jsonify({"error": "Minute non trouvée pour ce numéro de dit"}), 404

                return jsonify({
                    "numerodit": minute[0],  # Remplace par l'indice de la colonne appropriée
                    "statut": minute[7],     # Remplace par l'indice correct
                    # Ajoute d'autres champs ici si nécessaire
                })

    except Exception as e:
        return jsonify({"error": f"Erreur serveur : {str(e)}"}), 500
    finally:
        if 'conn' in locals() and conn:
            conn.close()

@app.route('/get-minutes-by-date/<date>', methods=['GET'])
def get_minutes_by_date(date):
    try:
        # Vérifier si la date est valide
        try:
            date_obj = datetime.strptime(date, '%Y-%m-%d').date()
        except ValueError:
            return jsonify({"error": f"Le format de la date '{date}' est invalide. Utilisez 'YYYY-MM-DD'."}), 400

        # Connexion à la base de données
        conn = get_db_connection()
        if conn is None:
            return jsonify({"error": "Erreur de connexion à la base de données"}), 500

        with conn:
            with conn.cursor() as cursor:
                # Exécuter la requête pour récupérer les minutes pour cette date
                cursor.execute("""
                    SELECT coddemins, numerodit, tytptitre, datinsc, resultat, vrefus, employe_id, statut, num, numero, direction, nss, signature
                    FROM minute
                    WHERE datinsc = %s
                """, (date_obj,))

                minutes = cursor.fetchall()

                if not minutes:
                    return jsonify({"error": "Aucune minute trouvée pour cette date."}), 404

                # Formater les résultats
                result = [{
                    'coddemins': m[0],
                    'numerodit': m[1],
                    'tytptitre': m[2],
                    'datinsc': m[3].strftime('%Y-%m-%d')  if hasattr(m[3], 'strftime') else m[3],
                    'resultat': m[4],
                    'vrefus': m[5],
                    'employe_id': m[6],
                    'statut': m[7],
                    'num': m[8],
                    'numero': m[9],
                    'direction': m[10],
                    'nss': m[11],
                    'signature': m[12]
                } for m in minutes]

                return jsonify(result), 200

    except Exception as e:
        return jsonify({"error": f"Erreur serveur : {str(e)}"}), 500

    finally:
        if 'conn' in locals() and conn:
            conn.close()
@app.route('/get-all-minutes', methods=['GET'])
def get_all_minutes():
    try:
        conn = get_db_connection()
        if conn is None:
            return jsonify({"error": "Erreur de connexion à la base de données"}), 500

        with conn.cursor() as cursor:
            cursor.execute("""
                SELECT employe_id, coddemins, numerodit, tytptitre, datinsc, resultat, vrefus, statut, num, numero, direction, nss
                FROM minute
            """)
            minutes = cursor.fetchall()

        if not minutes:
            return jsonify([]), 200  # Retourne une liste vide si aucune minute

        result = [{
            'employe_id': m[0],
            'coddemins': m[1],
            'numerodit': m[2],
            'tytptitre': m[3],
            'datinsc': m[4].strftime('%Y-%m-%d') if m[4] else None,
            'resultat': m[5],
            'vrefus': m[6],
            'statut': m[7],
            'num': m[8],
            'numero': m[9],
            'direction': m[10],
            'nss': m[11],
        } for m in minutes]

        return jsonify(result), 200

    except Exception as e:
        return jsonify({"error": f"Erreur serveur : {str(e)}"}), 500

    finally:
        if 'conn' in locals() and conn:
            conn.close()

if __name__ == "__main__":
   app.run(host='0.0.0.0', port=5000 , debug=True)
