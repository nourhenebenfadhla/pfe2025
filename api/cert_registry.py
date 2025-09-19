# cert_registry.py

from cryptography.hazmat.primitives import serialization
from cryptography.hazmat.backends import default_backend

class CertRegistry:
    def __init__(self):
        self.certificates = {}
        self.private_keys = {}

    def add_cert(self, cert_name, cert_data):
        """Ajouter un certificat au registre."""
        self.certificates[cert_name] = cert_data

    def add_private_key(self, key_name, private_key_data):
        """Ajouter une clé privée au registre."""
        self.private_keys[key_name] = private_key_data

    def get_cert(self, cert_name):
        """Récupérer un certificat depuis le registre."""
        return self.certificates.get(cert_name)

    def get_private_key(self, key_name):
        """Récupérer une clé privée depuis le registre."""
        return self.private_keys.get(key_name)

    def load_cert_from_file(self, cert_path):
        """Charger un certificat depuis un fichier PEM."""
        with open(cert_path, "rb") as cert_file:
            cert_data = cert_file.read()
        return cert_data

    def load_private_key_from_file(self, key_path):
        """Charger une clé privée depuis un fichier PEM."""
        with open(key_path, "rb") as key_file:
            key_data = key_file.read()
        private_key = serialization.load_pem_private_key(
            key_data, password=None, backend=default_backend()
        )
        return private_key
