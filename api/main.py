from fastapi import FastAPI, HTTPException, Path
from fastapi.middleware.cors import CORSMiddleware
from fastapi.responses import FileResponse
from fastapi.encoders import jsonable_encoder
from pydantic import BaseModel
from typing import List, Optional
from pymongo import MongoClient
from datetime import datetime
from bson import ObjectId
import hashlib
import json
import re
import os
from fastapi.staticfiles import StaticFiles

from collation import generer_pdf_minute_et_signer  # Ta fonction de génération/signature PDF
# Définition du pattern SHA256
hex_pattern = re.compile(r"^[a-fA-F0-9]{64}$")
app = FastAPI()
app.mount(
    "/minutes/non-signee",
    StaticFiles(directory=r"C:\Users\USER\Desktop\api\output"),
    name="non-signee"
)
# CORS : autoriser tous les domaines (à restreindre en prod)
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# ----------- MODELES -----------

class MinuteData(BaseModel):
    datinsc: str
    tytptitre: str
    vrefus: str
    num: str
    numero: str
    direction: str
    nss: str  # Timestamp en ms (string) attendu ici

class MinuteRequest(BaseModel):
    minute_data: MinuteData

class PdfInfo(BaseModel):
    pdf_url: str
    description: Optional[str] = None

class ConsultationRequest(BaseModel):
    nss: str  # Format : "YYYY/MM/DD"
    direction: str

class Inscription(BaseModel):
    titre: str
    url_pdf: str
class ConsultationResponse(BaseModel):
    page_garde_url: str
    inscriptions: List[Inscription]
class CollationnerResponse(BaseModel):
    status: str
    message: str
   
    mongo_id: str
    visible_data: dict
    hashvalue: str
    pdf_signed: str
    pdf_unsigned: str
# ----------- BASE DE DONNÉES -----------

client = MongoClient("mongodb://localhost:27017/")
db = client["PFE"]
minutes_collection = db["pfe"]

# ----------- UTILS -----------

def calculer_hash_fichier(pdf_path: str) -> str:
    sha256_hash = hashlib.sha256()
    with open(pdf_path, "rb") as f:
        for byte_block in iter(lambda: f.read(4096), b""):
            sha256_hash.update(byte_block)
    return sha256_hash.hexdigest()

def store_data_in_mongodb(minute_data: dict, pdf_path: str, hashvalue: str, pdf_unsigned: str):
    data_to_store = {
        **minute_data,
        "pdf_path": pdf_path,  # chemin du PDF signé
        "pdf_unsigned": pdf_unsigned,  # chemin du PDF non signé
        "hashvalue": hashvalue,
        "collation_date": datetime.utcnow(),
    }

    result = minutes_collection.insert_one(data_to_store)
    
    return str(result.inserted_id)

def parse_nss_date_yyyymmdd(nss_str: str) -> datetime:
    try:
        return datetime.strptime(nss_str, "%Y/%m/%d")
    except ValueError as e:
        raise HTTPException(status_code=400, detail=f"Format de nss invalide, attendu AAAA/MM/JJ : {e}")

def generate_hash(data: dict) -> str:
    # Convertir dict en JSON string avec clés triées (datetime doit être isoformaté avant)
    # On s'assure ici que datetime est bien converti en string
    data_for_hash = data.copy()
    if isinstance(data_for_hash.get("nss"), datetime):
        data_for_hash["nss"] = data_for_hash["nss"].isoformat()

    data_str = json.dumps(data_for_hash, sort_keys=True)
    return hashlib.sha256(data_str.encode('utf-8')).hexdigest()

# ----------- ROUTES -----------

@app.post("/collationner", response_model=CollationnerResponse)
def collationner(req: MinuteRequest):
    try:
        data = req.minute_data.dict()
        print("Données reçues :", data)

        try:
            timestamp_ms = int(data["nss"])
            date_obj = datetime.fromtimestamp(timestamp_ms / 1000)
            data["nss"] = date_obj
        except Exception as conv_err:
            raise HTTPException(status_code=400, detail=f"nss invalide : {conv_err}")

        # Générer le hash à partir des données
        hashvalue = generate_hash(data)

        # Générer le PDF
        signed_pdf_path, unsigned_pdf_path = generer_pdf_minute_et_signer(data, hashvalue)


        # Stocker dans MongoDB
        mongo_id = store_data_in_mongodb(data, signed_pdf_path, hashvalue,unsigned_pdf_path)

        # Convertir datetime en string AVANT filtrage
        data["nss"] = data["nss"].isoformat()

        filtered_data = {k: v for k, v in data.items() if k not in ["direction", "nss"]}

        response = {
            "status": "succès",
            "message": "Minute collationnée et signée avec succès.",
            "pdf_signed": signed_pdf_path,
            "pdf_unsigned": unsigned_pdf_path,
            "mongo_id": mongo_id,
            "visible_data": filtered_data,
            "hashvalue": hashvalue
        }

        return jsonable_encoder(response)

    except Exception as e:
        print("Erreur dans FastAPI :", e)
        raise HTTPException(status_code=500, detail=str(e))

@app.get("/minutes/pdf/{mongo_id}")
def get_signed_pdf(mongo_id: str):
    try:
        obj_id = ObjectId(mongo_id)
    except Exception:
        raise HTTPException(status_code=400, detail="ID Mongo invalide")

    minute = minutes_collection.find_one({"_id": obj_id})
    if not minute:
        raise HTTPException(status_code=404, detail="Minute non trouvée.")

    pdf_path = minute.get("pdf_path")
    if not pdf_path:
        raise HTTPException(status_code=404, detail="PDF non trouvé.")

    return FileResponse(pdf_path, media_type="application/pdf")

@app.get("/minutes/by-hash/{hashvalue}")
def get_minute_by_hash(hashvalue: str = Path(..., min_length=64, max_length=64)):
    if not hex_pattern.match(hashvalue):
        raise HTTPException(status_code=400, detail="Hash invalide")

    try:
        result = minutes_collection.find_one({"hashvalue": hashvalue})
        if not result:
            raise HTTPException(status_code=404, detail="Aucune donnée trouvée pour ce hash.")
        # Convertir ObjectId et datetime en string
        result["_id"] = str(result["_id"])
        if "nss" in result and isinstance(result["nss"], datetime):
            result["nss"] = result["nss"].isoformat()
        return jsonable_encoder(result)
    except Exception as e:
        raise HTTPException(status_code=500, detail=f"Erreur serveur : {str(e)}")
from fastapi import Response
from fastapi.responses import FileResponse
import os

@app.get("/minutes/non-signee/{filename}", response_class=FileResponse)
def get_pdf(filename: str):
    file_path = os.path.join("minutes", "non-signee", filename)

    if not os.path.exists(file_path):
        raise HTTPException(status_code=404, detail="Fichier non trouvé.")

    return FileResponse(
        path=file_path,
        media_type="application/pdf",
        filename=filename,
        headers={"Content-Disposition": f"inline; filename={filename}"}
    )

@app.post("/consultation_titre", response_model=ConsultationResponse)
def consultation_titre(req: ConsultationRequest):
    print("Requête reçue FastAPI:", req)
    # Parse la date nss (string) en datetime
    nss_date = parse_nss_date_yyyymmdd(req.nss)
    direction = req.direction.lower()

    # Requête MongoDB pour chercher un document avec ce nss et direction
    # Comme dans la fonction get_pdfs_inscriptions, on recherche sur la journée entière
    start_date = datetime(nss_date.year, nss_date.month, nss_date.day)
    end_date = datetime(nss_date.year, nss_date.month, nss_date.day, 23, 59, 59)

    query = {
        "nss": {"$gte": start_date, "$lte": end_date},
        "direction": direction
    }

    # Chercher UN document correspondant
    doc = minutes_collection.find_one(query)

    if not doc:
        raise HTTPException(status_code=404, detail="Aucune inscription trouvée pour ce NSS et cette direction.")

    # Récupérer le chemin PDF non signé du document
    pdf_unsigned_path = doc.get("pdf_unsigned")
    if not pdf_unsigned_path:
        # Fallback si champ pdf_unsigned non trouvé, essayer pdf_path
        pdf_unsigned_path = doc.get("pdf_path")

    if not pdf_unsigned_path or not os.path.exists(pdf_unsigned_path):
        raise HTTPException(status_code=404, detail="PDF non signé non trouvé sur le serveur.")

    # Extraire uniquement le nom de fichier depuis le chemin
    filename = os.path.basename(pdf_unsigned_path)

    # Construire l'URL accessible via ta route /minutes/non-signee/{filename}
    page_garde_url = f"http://localhost:8000/minutes/non-signee/{filename}"

    # Récupérer les inscriptions (autres PDFs liés)
    inscriptions = get_pdfs_inscriptions(nss_date, direction)

    # Retourner l'URL du PDF non signé + la liste des inscriptions
    return ConsultationResponse(
        page_garde_url=page_garde_url,
        inscriptions=inscriptions
    )


@app.get("/result")
def get_result():
    result = {
        "_id": {"$oid": "683fe9d89442df7f64657899"},
        "tytptitre": "دين لفائدة الديوان الوطني للملكية العقارية",
        "vrefus": "تونس في 07مارس 2025 ...",
        # autres champs...
    }

    return app.response_class(
        response=json.dumps(result, ensure_ascii=False),
        status=200,
        media_type='application/json; charset=utf-8'
    )
def get_pdfs_inscriptions(nss_date: datetime, direction: str) -> List[Inscription]:
    start_date = datetime(nss_date.year, nss_date.month, nss_date.day)
    end_date = datetime(nss_date.year, nss_date.month, nss_date.day, 23, 59, 59)

    query = {
        "nss": {"$gte": start_date, "$lte": end_date},
        "direction": direction
    }

    # Récupérer tous les documents qui correspondent à la recherche
    docs = list(minutes_collection.find(query))

    inscriptions_list = []
    for doc in docs:
        pdf_path = doc.get("pdf_unsigned") or doc.get("pdf_path")
        if pdf_path and os.path.exists(pdf_path):
            filename = os.path.basename(pdf_path)
            url_pdf = f"http://localhost:8000/minutes/non-signee/{filename}"
            titre = doc.get("titre", "Inscription PDF")
            inscriptions_list.append(Inscription(titre=titre, url_pdf=url_pdf))
    return inscriptions_list
