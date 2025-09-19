import os
from fpdf import FPDF
import subprocess
from datetime import datetime
import qrcode
from io import BytesIO
from pyhanko.sign import signers
from pyhanko.pdf_utils.incremental_writer import IncrementalPdfFileWriter
from pyhanko.sign.fields import SigFieldSpec
from pyhanko.sign.signers import PdfSignatureMetadata
from pyhanko.sign.fields import append_signature_field
from fpdf import FPDF
from datetime import datetime
import os
import arabic_reshaper
from bidi.algorithm import get_display
import arabic_reshaper
from bidi.algorithm import get_display
import hashlib
import textwrap
def generate_qr_code(hash_value):
    ip_address = "192.168.0.217"
    port = 8000
    full_url = f"http://{ip_address}:{port}/minutes/by-hash/{hash_value}"
    
    qr = qrcode.QRCode(version=1, box_size=10, border=5)
    qr.add_data(full_url)
    qr.make(fit=True)
    img = qr.make_image(fill='black', back_color='white')
    buffer = BytesIO()
    img.save(buffer, format="PNG")
    buffer.seek(0)
    return buffer


def generate_pdf_with_qr(username, qr_data):
    pdf = FPDF()
    pdf.add_page()
    pdf.set_font("Arial", size=12)
    pdf.cell(200, 10, txt=f"Minute générée par {username}", ln=True, align="C")

    qr_buffer = generate_qr_code(qr_data)
    # Le module FPDF n'accepte pas directement BytesIO, il faut sauvegarder temporairement l'image
    temp_qr_path = "output/temp_qr.png"
    with open(temp_qr_path, "wb") as f:
        f.write(qr_buffer.getbuffer())

    pdf.image(temp_qr_path, x=80, y=40, w=50, h=50)

    os.makedirs("output", exist_ok=True)
    output_pdf_path = "output/qr_pdf.pdf"
    pdf.output(output_pdf_path)

    # Supprimer l'image temporaire
    os.remove(temp_qr_path)

    return output_pdf_path

def generer_pdf(username):
    now = datetime.now()
    timestamp = now.strftime("%Y-%m-%d %H:%M:%S")

    pdf = FPDF()
    pdf.add_page()
    pdf.set_font("Arial", size=12)
    pdf.cell(200, 10, txt="Contenu de la minute", ln=True, align="C")
    pdf.cell(200, 10, txt=f"Minute générée par {username} le {timestamp}", ln=True, align="C")

    os.makedirs("output", exist_ok=True)
    chemin_pdf = "output/output.pdf"
    pdf.output(chemin_pdf)
    return chemin_pdf

def signer_pdf(pdf_input, pdf_output):
    with open("C:/Users/USER/Desktop/api/pfx_certs/pass.txt") as f:
        password = f.read().strip()

    signer = signers.SimpleSigner.load_pkcs12(
        pfx_file="C:/Users/USER/Desktop/api/pfx_certs/hamza.pfx",
        passphrase=password.encode()
    )

    with open(pdf_input, "rb") as inf:
        w = IncrementalPdfFileWriter(inf)

        # Ajouter un champ de signature avec append_signature_field (et non w.add_signature_field)
        append_signature_field(
            w,
            SigFieldSpec(
                sig_field_name="Signature1",
                on_page=0,
               box=(50, 50, 250, 150)

  # Position plus haute

            )
        )

        meta = PdfSignatureMetadata(field_name="Signature1", reason="Signature de la minute")

        with open(pdf_output, "wb") as outf:
            signers.sign_pdf(
                w,
                signature_meta=meta,
                signer=signer,
                output=outf
            )

    print("PDF signé avec champ Signature1 ajouté.")
def generate_hash(data: dict) -> str:
    sorted_data = json.dumps(data, sort_keys=True, ensure_ascii=False)
    return hashlib.sha256(sorted_data.encode('utf-8')).hexdigest()    

# ... (tes autres fonctions comme generate_qr_code, generate_pdf_with_qr, signer_pdf)
# RTL + reshaping
def reshape_rtl(text):
    if not text:
        return ""
    reshaped_text = arabic_reshaper.reshape(text)
    return get_display(reshaped_text)
def reshape_rtl(text):
    reshaped_text = arabic_reshaper.reshape(text)
    bidi_text = get_display(reshaped_text)
    return bidi_text
def generer_pdf_minute_et_signer(minute_data, hashvalue):
    

    # Répertoire de sortie
    output_dir = r"C:\Users\USER\Desktop\api\output"
    os.makedirs(output_dir, exist_ok=True)

    # Nom de fichier unique avec timestamp
    now = datetime.now()
    timestamp = now.strftime("%Y%m%d_%H%M%S")
    base_filename = f"minute_{timestamp}"

    chemin_pdf = os.path.join(output_dir, f"{base_filename}_non_signee.pdf")
    pdf_signe = os.path.join(output_dir, f"{base_filename}_signee.pdf")

    # Création du PDF
    pdf = FPDF()
    pdf.add_page()

    pdf.add_font("Amiri", "", "fonts/Amiri-Regular.ttf", uni=True)
    pdf.set_font("Amiri", size=14)

    # Générer QR code
    qr_buffer = generate_qr_code(hashvalue)
    temp_qr_path = os.path.join(output_dir, f"temp_qr_{timestamp}.png")
    with open(temp_qr_path, "wb") as f:
        f.write(qr_buffer.getbuffer())

    # Ajout du QR code et du contenu
    pdf.image(temp_qr_path, x=160, y=10, w=40)
    pdf.set_xy(10, 10)
    pdf.multi_cell(130, 10, txt=reshape_rtl(f"معرف الرسم العقاري: {minute_data.get('numero', '')}"), align="R")
    pdf.multi_cell(130, 10, txt=reshape_rtl(f"العملية العقارية: {minute_data.get('tytptitre', '')}"), align="R")
    pdf.ln(60)

    ligne_info = f"مراجع الترسيم: {minute_data.get('num', '')}"
    pdf.multi_cell(0, 10, txt=reshape_rtl(ligne_info), align="R")
    pdf.ln(10)

    contenu = minute_data.get('vrefus', '').strip()
    lignes = contenu.split('\n')

    print("Lignes originales :")
    for i, ligne in enumerate(lignes):
        print(f"{i}: {ligne}")

    y_start = pdf.get_y()
    line_height = 10
    current_y = y_start
    max_chars_per_line = 70

    for ligne in lignes:
        if ligne.strip():
            sublines = textwrap.wrap(ligne.strip(), width=max_chars_per_line)
            for subline in sublines:
                pdf.set_xy(10, current_y)
                pdf.cell(0, line_height, txt=reshape_rtl(subline), align="R")
                current_y += line_height
        else:
            current_y += line_height

    # Sauvegarder le PDF non signé
    pdf.output(chemin_pdf)

    # Signer le PDF et sauvegarder
    signer_pdf(chemin_pdf, pdf_signe)

    # Supprimer le QR temporaire
    os.remove(temp_qr_path)

    return pdf_signe, chemin_pdf
